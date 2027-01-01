package dev.cluvex.strata.feature.db

import android.app.Application
import android.database.sqlite.SQLiteDatabase
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.cluvex.strata.R
import dev.cluvex.strata.core.db.DatabaseEditor
import dev.cluvex.strata.core.db.DbColumn
import dev.cluvex.strata.core.db.DbFilterKind
import dev.cluvex.strata.core.db.DbIndex
import dev.cluvex.strata.core.db.DbTrigger
import dev.cluvex.strata.core.db.DbResult
import dev.cluvex.strata.core.db.DbTableInfo
import dev.cluvex.strata.core.i18n.tr
import dev.cluvex.strata.core.fs.FileAccess
import dev.cluvex.strata.core.root.RootManager
import dev.cluvex.strata.core.shizuku.ShizukuManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class DbUiState(
    val loading: Boolean = true,
    val loadingMore: Boolean = false,
    val error: String? = null,
    val path: String = "",
    val readOnly: Boolean = false,
    val tables: List<DbTableInfo> = emptyList(),
    val table: String? = null,
    val columns: List<DbColumn> = emptyList(),
    val result: DbResult? = null,
    val sqlMode: Boolean = false,
    val sql: String = "",
    val message: String? = null,
    val filterColumn: String? = null,
    val filterValue: String = "",
    val filterKind: DbFilterKind = DbFilterKind.CONTAINS,
    val totalRows: Int = 0,
    val indexes: List<DbIndex> = emptyList(),
    val triggers: List<DbTrigger> = emptyList(),
    val tableSql: String = "",
    val sqlTimeMs: Long = 0L,
    val allIndexes: List<DbIndex> = emptyList(),
    val allTriggers: List<DbTrigger> = emptyList(),
)

class DbViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(DbUiState())
    val state: StateFlow<DbUiState> = _state.asStateFlow()

    private data class LoadedDb(
        val tables: List<DbTableInfo>,
        val readOnly: Boolean,
        val indexes: List<DbIndex>,
        val triggers: List<DbTrigger>,
    )

    private data class TablePage(
        val columns: List<DbColumn>,
        val page: DbResult,
        val total: Int,
        val indexes: List<DbIndex>,
        val triggers: List<DbTrigger>,
        val sql: String,
    )

    private var database: SQLiteDatabase? = null
    private var cacheFile: File? = null
    private var sourceFile: File? = null
    private var writeBackAccess: FileAccess? = null
    private var rootEnabled = false

    private suspend fun privilegedAccess(rootEnabled: Boolean): FileAccess? {
        if (rootEnabled) RootManager.access()?.let { return it }
        if (RootManager.isGranted) RootManager.access()?.let { return it }
        if (ShizukuManager.isReady) ShizukuManager.access()?.let { return it }
        return null
    }

    private suspend fun persistCopiedFile() {
        val source = sourceFile ?: return
        val access = writeBackAccess ?: return
        val cache = cacheFile ?: return
        database?.close()
        database = null
        withContext(Dispatchers.IO) {
            access.openOutput(access.file(source.path)).use { output ->
                cache.inputStream().use { input -> input.copyTo(output, 256 * 1024) }
            }
        }
        database = DatabaseEditor.open(cache.path, writable = true)
    }

    fun load(path: String, rootEnabled: Boolean) {
        this.rootEnabled = rootEnabled
        _state.value = DbUiState(path = path)
        viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    closeDatabase()
                    cacheFile = null
                    sourceFile = null
                    writeBackAccess = null
                    val original = File(path)
                    val privileged = privilegedAccess(rootEnabled)
                    var target = original
                    var readOnly = !original.canWrite()
                    var access: FileAccess? = null
                    if ((!original.canRead() || !original.canWrite()) && privileged != null) {
                        val copy = File(getApplication<Application>().cacheDir, "db-editor/${original.name}")
                        copy.parentFile?.mkdirs()
                        if (original.canRead()) {
                            original.inputStream().use { input ->
                                copy.outputStream().use { output -> input.copyTo(output, 256 * 1024) }
                            }
                        } else {
                            privileged.openInput(privileged.file(path)).use { input ->
                                copy.outputStream().use { output -> input.copyTo(output, 256 * 1024) }
                            }
                        }
                        target = copy
                        cacheFile = copy
                        sourceFile = original
                        access = privileged
                        readOnly = false
                    }
                    writeBackAccess = access
                    val db = DatabaseEditor.open(target.path, writable = !readOnly)
                    database = db
                    val tables = DatabaseEditor.tables(db)
                    LoadedDb(
                        tables = tables,
                        readOnly = readOnly,
                        indexes = DatabaseEditor.allIndexes(db),
                        triggers = DatabaseEditor.allTriggers(db),
                    )
                }
            }
            result.onSuccess { loaded ->
                _state.update {
                    it.copy(
                        loading = false,
                        tables = loaded.tables,
                        readOnly = loaded.readOnly,
                        allIndexes = loaded.indexes,
                        allTriggers = loaded.triggers,
                    )
                }
            }.onFailure { error ->
                _state.update { it.copy(loading = false, error = error.message ?: tr(R.string.db_open_failed)) }
            }
        }
    }

    fun selectTable(name: String?) {
        if (name == null) {
            _state.update {
                it.copy(
                    table = null,
                    columns = emptyList(),
                    result = null,
                    error = null,
                    filterColumn = null,
                    filterValue = "",
                    filterKind = DbFilterKind.CONTAINS,
                    totalRows = 0,
                    indexes = emptyList(),
                    triggers = emptyList(),
                    tableSql = "",
                )
            }
            return
        }
        val current = _state.value
        _state.update {
            it.copy(
                table = name,
                result = null,
                error = null,
                filterColumn = null,
                filterValue = "",
                filterKind = DbFilterKind.CONTAINS,
                totalRows = 0,
                indexes = emptyList(),
                triggers = emptyList(),
                tableSql = "",
            )
        }
        queryTable(reset = true, filterColumn = null, filterValue = "", kind = DbFilterKind.CONTAINS)
    }

    fun setFilter(column: String?, value: String, kind: DbFilterKind) {
        if (_state.value.table == null) return
        _state.update { it.copy(filterColumn = column, filterValue = value, filterKind = kind) }
        queryTable(reset = true, filterColumn = column, filterValue = value, kind = kind)
    }

    fun clearFilter() {
        if (_state.value.table == null) return
        _state.update { it.copy(filterColumn = null, filterValue = "", filterKind = DbFilterKind.CONTAINS) }
        queryTable(reset = true, filterColumn = null, filterValue = "", kind = DbFilterKind.CONTAINS)
    }

    private fun queryTable(reset: Boolean, filterColumn: String?, filterValue: String, kind: DbFilterKind, append: Boolean = false) {
        val db = database ?: return
        val table = _state.value.table ?: return
        val existingRows = if (append) _state.value.result?.rows.orEmpty() else emptyList()
        val offset = existingRows.size
        viewModelScope.launch {
            _state.update { it.copy(loading = reset, loadingMore = append, error = null) }
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val columns = DatabaseEditor.columns(db, table)
                    val page = DatabaseEditor.readTable(
                        db = db,
                        table = table,
                        limit = PAGE_SIZE,
                        offset = offset,
                        filterColumn = filterColumn,
                        filterValue = filterValue,
                        filterKind = kind,
                        columns = columns,
                    )
                    val total = if (reset) {
                        DatabaseEditor.countRows(db, table, filterColumn, filterValue, kind, columns)
                    } else {
                        _state.value.totalRows
                    }
                    val info = _state.value.tables.firstOrNull { it.name == table }
                    TablePage(
                        columns = columns,
                        page = page,
                        total = total,
                        indexes = DatabaseEditor.indexes(db, table),
                        triggers = DatabaseEditor.triggers(db, table),
                        sql = info?.sql.orEmpty(),
                    )
                }
            }
            result.onSuccess { loaded ->
                _state.update { state ->
                    val merged = if (append) {
                        val base = state.result
                        if (base == null) loaded.page else base.copy(rows = base.rows + loaded.page.rows)
                    } else {
                        loaded.page
                    }
                    state.copy(
                        loading = false,
                        loadingMore = false,
                        columns = loaded.columns,
                        result = merged,
                        totalRows = loaded.total,
                        indexes = loaded.indexes,
                        triggers = loaded.triggers,
                        tableSql = loaded.sql,
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        loading = false,
                        loadingMore = false,
                        error = error.message ?: error.javaClass.simpleName,
                    )
                }
            }
        }
    }

    fun loadMore() {
        val state = _state.value
        val shown = state.result?.rows?.size ?: 0
        if (state.loading || state.loadingMore || shown >= state.totalRows) return
        queryTable(reset = false, filterColumn = state.filterColumn, filterValue = state.filterValue, kind = state.filterKind, append = true)
    }

    fun setSqlMode(enabled: Boolean) = _state.update { it.copy(sqlMode = enabled, error = null, message = null) }

    fun setSql(sql: String) = _state.update { it.copy(sql = sql) }

    fun runSql() {
        val db = database ?: return
        val sql = _state.value.sql.trim()
        if (sql.isEmpty()) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, message = null) }
            runCatching {
                val started = System.nanoTime()
                val result = withContext(Dispatchers.IO) { DatabaseEditor.execute(db, sql) }
                if (result.columns.isEmpty() && writeBackAccess != null) persistCopiedFile()
                val elapsed = (System.nanoTime() - started) / 1_000_000L
                result to elapsed
            }
                .onSuccess { (result, elapsed) ->
                    _state.update { it.copy(loading = false, result = result, message = result.message, totalRows = result.rows.size, sqlTimeMs = elapsed) }
                }
                .onFailure { error ->
                    _state.update { it.copy(loading = false, error = error.message ?: error.javaClass.simpleName) }
                }
        }
    }

    fun refreshTable() {
        val state = _state.value
        val table = state.table
        if (table == null) {
            load(state.path, rootEnabled)
        } else {
            queryTable(reset = true, filterColumn = state.filterColumn, filterValue = state.filterValue, kind = state.filterKind)
        }
    }

    fun updateRow(rowId: String, values: Map<String, String?>) {
        val db = database ?: return
        val table = _state.value.table ?: return
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { DatabaseEditor.updateRow(db, table, rowId, values) }
                persistCopiedFile()
            }
                .onSuccess {
                    _state.update { it.copy(message = tr(R.string.db_saved)) }
                    refreshTable()
                }
                .onFailure { error -> _state.update { it.copy(error = error.message ?: error.javaClass.simpleName) } }
        }
    }

    fun insertRow(values: Map<String, String?>) {
        val db = database ?: return
        val table = _state.value.table ?: return
        val info = _state.value.tables.firstOrNull { it.name == table }
        if (info?.isView == true) return
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { DatabaseEditor.insertRow(db, table, values) }
                persistCopiedFile()
            }
                .onSuccess {
                    _state.update { it.copy(message = tr(R.string.db_inserted)) }
                    refreshTable()
                }
                .onFailure { error -> _state.update { it.copy(error = error.message ?: error.javaClass.simpleName) } }
        }
    }

    fun deleteRow(rowId: String) {
        val db = database ?: return
        val table = _state.value.table ?: return
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { DatabaseEditor.deleteRow(db, table, rowId) }
                persistCopiedFile()
            }
                .onSuccess {
                    _state.update { it.copy(message = tr(R.string.db_deleted)) }
                    refreshTable()
                }
                .onFailure { error -> _state.update { it.copy(error = error.message ?: error.javaClass.simpleName) } }
        }
    }

    fun consumeMessage() = _state.update { it.copy(message = null) }

    private fun closeDatabase() {
        runCatching { database?.close() }
        database = null
    }

    override fun onCleared() {
        closeDatabase()
    }

    companion object {
        private const val PAGE_SIZE = 200
    }
}
