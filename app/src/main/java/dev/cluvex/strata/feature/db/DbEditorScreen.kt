@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package dev.cluvex.strata.feature.db

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.cluvex.strata.R
import dev.cluvex.strata.core.db.DbColumn
import dev.cluvex.strata.core.db.DbFilterKind
import dev.cluvex.strata.core.db.DbIndex
import dev.cluvex.strata.core.db.DbResult
import dev.cluvex.strata.core.db.DbTableInfo
import dev.cluvex.strata.core.db.DbTrigger
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun DbEditorScreen(
    path: String,
    rootEnabled: Boolean,
    onBack: () -> Unit,
    vm: DbViewModel = viewModel(),
) {
    LaunchedEffect(path) { vm.load(path, rootEnabled) }
    val ui by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var editing by remember { mutableStateOf<Pair<String, List<String?>>?>(null) }
    var adding by remember { mutableStateOf(false) }
    var schema by remember { mutableStateOf<String?>(null) }
    var menu by remember { mutableStateOf(false) }
    var tab by remember(ui.table) { mutableIntStateOf(0) }
    var homeTab by remember { mutableIntStateOf(0) }
    val tableInfo = ui.tables.firstOrNull { it.name == ui.table }
    BackHandler(onBack = onBack)
    LaunchedEffect(ui.message) {
        ui.message?.let { snackbar.showSnackbar(it); vm.consumeMessage() }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(ui.table ?: stringResource(R.string.db_title), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(File(path).name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (ui.sqlMode) vm.setSqlMode(false) else if (ui.table != null) vm.selectTable(null) else onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
                actions = {
                    IconButton(onClick = { vm.setSqlMode(!ui.sqlMode) }) {
                        Icon(Icons.Rounded.Code, contentDescription = stringResource(R.string.db_sql))
                    }
                    IconButton(onClick = vm::refreshTable) {
                        Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.common_refresh))
                    }
                    Box {
                        IconButton(onClick = { menu = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.common_more))
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            if (ui.table != null) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.db_schema)) },
                                    leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                                    onClick = {
                                        menu = false
                                        schema = tableInfo?.sql?.takeIf { it.isNotBlank() } ?: ""
                                    },
                                )
                                if (!ui.readOnly && tableInfo?.isView != true) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.db_add_row)) },
                                        leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                                        onClick = { menu = false; adding = true },
                                    )
                                }
                            }
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                ui.loading && ui.result == null && ui.tables.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingIndicator()
                }
                ui.error != null && ui.result == null -> Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(ui.error ?: "", color = MaterialTheme.colorScheme.error)
                }
                ui.sqlMode -> SqlPanel(ui, vm::setSql, vm::runSql)
                ui.table == null -> Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            R.string.db_home_tables,
                            R.string.db_home_views,
                            R.string.db_home_indexes,
                            R.string.db_home_triggers,
                        ).forEachIndexed { index, label ->
                            FilterChip(
                                selected = homeTab == index,
                                onClick = { homeTab = index },
                                label = { Text(stringResource(label)) },
                            )
                        }
                    }
                    when (homeTab) {
                        0 -> TableList(ui.tables.filter { !it.isView }, ui.readOnly, vm::selectTable)
                        1 -> TableList(ui.tables.filter { it.isView }, ui.readOnly, vm::selectTable)
                        2 -> IndexList(ui.allIndexes)
                        else -> TriggerList(ui.allTriggers)
                    }
                }
                else -> Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = tab == 0,
                            onClick = { tab = 0 },
                            label = { Text(stringResource(R.string.db_structure)) },
                            leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                        )
                        FilterChip(
                            selected = tab == 1,
                            onClick = { tab = 1 },
                            label = { Text(stringResource(R.string.db_data_table)) },
                            leadingIcon = { Icon(Icons.Rounded.TableChart, contentDescription = null) },
                        )
                    }
                    if (tab == 0) {
                        StructureView(ui, tableInfo, ui.readOnly)
                    } else {
                        TableView(
                            ui = ui,
                            onEdit = { row -> editing = row },
                            onLoadMore = vm::loadMore,
                            onFilter = vm::setFilter,
                            onClearFilter = vm::clearFilter,
                        )
                    }
                }
            }
        }
    }
    if (ui.error != null && ui.result != null) {
        Text(ui.error ?: "", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(8.dp))
    }
    editing?.let { (rowId, values) ->
        val columns = ui.result?.columns.orEmpty()
        EditRowDialog(
            columns = columns,
            values = values,
            onSave = { updated ->
                vm.updateRow(rowId, updated)
                editing = null
            },
            onDelete = {
                vm.deleteRow(rowId)
                editing = null
            },
            onDismiss = { editing = null },
        )
    }
    if (adding) {
        AddRowDialog(
            columns = ui.columns,
            onSave = { values -> vm.insertRow(values); adding = false },
            onDismiss = { adding = false },
        )
    }
    schema?.let { sql ->
        AlertDialog(
            onDismissRequest = { schema = null },
            title = { Text(stringResource(R.string.db_schema)) },
            text = {
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    SelectionContainer {
                        Text(
                            sql.ifBlank { stringResource(R.string.db_schema_empty) },
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { schema = null }) { Text(stringResource(R.string.common_close)) } },
        )
    }
}

@Composable
private fun StructureView(ui: DbUiState, tableInfo: DbTableInfo?, readOnly: Boolean) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (readOnly) {
            item {
                Text(
                    stringResource(R.string.db_readonly),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.db_basic_info), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    InfoLine(stringResource(R.string.db_table_name), ui.table.orEmpty())
                    InfoLine(
                        stringResource(R.string.db_table_type),
                        stringResource(if (tableInfo?.isView == true) R.string.db_view else R.string.db_table),
                    )
                    InfoLine(stringResource(R.string.db_records), ui.totalRows.toString())
                    val sql = ui.tableSql.ifBlank { tableInfo?.sql.orEmpty() }
                    if (sql.isNotBlank()) {
                        Text(stringResource(R.string.db_table_sql), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                        SelectionContainer {
                            Text(sql, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.db_fields), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    if (ui.columns.isEmpty()) {
                        Text(stringResource(R.string.db_schema_empty), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ui.columns.forEach { column -> ColumnRow(column) }
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.db_indexes), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    if (ui.indexes.isEmpty()) {
                        Text(stringResource(R.string.db_no_indexes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ui.indexes.forEach { index -> IndexRow(index) }
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.db_triggers), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    if (ui.triggers.isEmpty()) {
                        Text(stringResource(R.string.db_no_triggers), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ui.triggers.forEach { trigger -> TriggerRow(trigger) }
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(110.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun ColumnRow(column: DbColumn) {
    Column(Modifier.padding(vertical = 3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(column.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Monospace)
            if (column.type.isNotBlank()) {
                Text(column.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            if (column.primaryKey) {
                Text(
                    stringResource(R.string.db_primary_key),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            if (column.notNull) {
                Text(
                    stringResource(R.string.db_not_null),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            if (column.defaultValue != null) {
                Text(
                    stringResource(R.string.db_default_value, column.defaultValue),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun IndexRow(index: DbIndex) {
    Column(Modifier.padding(vertical = 3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(index.name, style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace)
            if (index.unique) {
                Text(stringResource(R.string.db_unique), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            }
        }
        if (index.columns.isNotEmpty()) {
            Text(index.columns.joinToString(", "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (index.sql.isNotBlank()) {
            SelectionContainer {
                Text(index.sql, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

@Composable
private fun TriggerRow(trigger: DbTrigger) {
    Column(Modifier.padding(vertical = 3.dp)) {
        Text(trigger.name, style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace)
        if (trigger.sql.isNotBlank()) {
            SelectionContainer {
                Text(trigger.sql, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

@Composable
private fun TableList(tables: List<DbTableInfo>, readOnly: Boolean, onSelect: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val shown = remember(tables, query) {
        val q = query.trim()
        if (q.isEmpty()) tables else tables.filter { it.name.contains(q, ignoreCase = true) || it.sql.contains(q, ignoreCase = true) }
    }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(R.string.db_search_tables)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (readOnly) {
            Text(
                stringResource(R.string.db_readonly),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        LazyColumn(Modifier.fillMaxSize()) {
            if (shown.isEmpty()) {
                item {
                    Text(stringResource(R.string.db_no_tables), modifier = Modifier.padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(shown, key = { it.name }) { table ->
                ListItem(
                    content = {
                        Text(table.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
                    supportingContent = {
                        Column {
                            val counts = if (table.rows >= 0 && table.columnCount >= 0) {
                                stringResource(R.string.db_table_counts, table.columnCount, table.rows)
                            } else if (table.columnCount >= 0) {
                                stringResource(R.string.db_table_columns, table.columnCount)
                            } else ""
                            if (counts.isNotEmpty()) {
                                Text(counts, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(
                                table.sql.ifBlank { table.name },
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    },
                    leadingContent = { Icon(Icons.Rounded.TableChart, contentDescription = null) },
                    trailingContent = if (table.isView) {
                        { Text(stringResource(R.string.db_view), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary) }
                    } else {
                        null
                    },
                    modifier = Modifier.clickable { onSelect(table.name) },
                )
            }
        }
    }
}

@Composable
private fun IndexList(indexes: List<DbIndex>) {
    if (indexes.isEmpty()) {
        Text(
            stringResource(R.string.db_no_indexes),
            modifier = Modifier.padding(24.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(indexes, key = { "${it.table}/${it.name}" }) { index ->
            ListItem(
                content = { Text(index.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                supportingContent = {
                    Column {
                        Text(
                            index.table,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (index.columns.isNotEmpty()) {
                            Text(
                                index.columns.joinToString(", "),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                leadingContent = { Icon(Icons.Rounded.Info, contentDescription = null) },
                trailingContent = if (index.unique) {
                    { Text(stringResource(R.string.db_unique), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary) }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun TriggerList(triggers: List<DbTrigger>) {
    if (triggers.isEmpty()) {
        Text(
            stringResource(R.string.db_no_triggers),
            modifier = Modifier.padding(24.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(triggers, key = { "${it.table}/${it.name}" }) { trigger ->
            ListItem(
                content = { Text(trigger.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                supportingContent = {
                    Column {
                        Text(
                            trigger.table,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            trigger.sql,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                },
                leadingContent = { Icon(Icons.Rounded.Code, contentDescription = null) },
            )
        }
    }
}

@Composable
private fun TableView(
    ui: DbUiState,
    onEdit: (Pair<String, List<String?>>) -> Unit,
    onLoadMore: () -> Unit,
    onFilter: (String?, String, DbFilterKind) -> Unit,
    onClearFilter: () -> Unit,
) {
    val result = ui.result
    val rowIdIndex = result?.columns?.indexOfFirst { it == "_rowid_" || it == "rowid" } ?: -1
    Column(Modifier.fillMaxSize()) {
        FilterBar(
            key = ui.table,
            columns = ui.columns,
            initialColumn = ui.filterColumn,
            initialValue = ui.filterValue,
            initialKind = ui.filterKind,
            onFilter = onFilter,
            onClear = onClearFilter,
        )
        if (ui.loading) {
            LoadingIndicator(Modifier.padding(8.dp))
        } else if (result != null) {
            val shown = result.rows.size
            Text(
                stringResource(R.string.db_total_rows, shown, ui.totalRows),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
            Box(Modifier.fillMaxWidth().weight(1f)) {
                ResultGrid(
                    result = result,
                    onRowClick = if (rowIdIndex >= 0) {
                        { row -> row.getOrNull(rowIdIndex)?.let { id -> onEdit(id to row) } }
                    } else {
                        null
                    },
                )
            }
            if (shown < ui.totalRows) {
                TextButton(
                    onClick = onLoadMore,
                    enabled = !ui.loadingMore,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(stringResource(R.string.db_load_more))
                }
            }
        }
    }
}

@Composable
private fun FilterBar(
    key: String?,
    columns: List<DbColumn>,
    initialColumn: String?,
    initialValue: String,
    initialKind: DbFilterKind,
    onFilter: (String?, String, DbFilterKind) -> Unit,
    onClear: () -> Unit,
) {
    var column by remember(key) { mutableStateOf(initialColumn) }
    var kind by remember(key) { mutableStateOf(initialKind) }
    var draft by remember(key) { mutableStateOf(initialValue) }
    var menu by remember { mutableStateOf(false) }
    var kindMenu by remember { mutableStateOf(false) }
    LaunchedEffect(key, draft, column, kind) {
        delay(300)
        if (draft.isEmpty() && column == null && kind == initialKind) return@LaunchedEffect
        onFilter(column, draft, kind)
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            OutlinedButton(onClick = { menu = true }) {
                Text(
                    column ?: stringResource(R.string.db_filter_all_columns),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.db_filter_all_columns)) },
                    onClick = { menu = false; column = null },
                )
                columns.forEach { c ->
                    DropdownMenuItem(
                        text = { Text(c.name) },
                        onClick = { menu = false; column = c.name },
                    )
                }
            }
        }
        Box {
            OutlinedButton(onClick = { kindMenu = true }) {
                Text(stringResource(kind.label()), maxLines = 1)
            }
            DropdownMenu(expanded = kindMenu, onDismissRequest = { kindMenu = false }) {
                DbFilterKind.entries.forEach { k ->
                    DropdownMenuItem(
                        text = { Text(stringResource(k.label())) },
                        onClick = { kindMenu = false; kind = k },
                    )
                }
            }
        }
        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it },
            placeholder = { Text(stringResource(R.string.db_filter_hint)) },
            singleLine = true,
            modifier = Modifier.weight(1f),
            trailingIcon = if (draft.isNotEmpty() || column != null) {
                {
                    IconButton(onClick = {
                        draft = ""
                        column = null
                        kind = DbFilterKind.CONTAINS
                        onClear()
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.db_filter_clear))
                    }
                }
            } else {
                null
            },
        )
    }
}

private fun DbFilterKind.label(): Int = when (this) {
    DbFilterKind.CONTAINS -> R.string.db_filter_contains
    DbFilterKind.EQUALS -> R.string.db_filter_equals
    DbFilterKind.GREATER -> R.string.db_filter_greater
    DbFilterKind.GREATER_EQUAL -> R.string.db_filter_greater_equal
    DbFilterKind.LESS -> R.string.db_filter_less
    DbFilterKind.LESS_EQUAL -> R.string.db_filter_less_equal
    DbFilterKind.STARTS -> R.string.db_filter_starts
    DbFilterKind.ENDS -> R.string.db_filter_ends
}

@Composable
private fun ResultGrid(result: DbResult, onRowClick: ((List<String?>) -> Unit)? = null) {
    if (result.columns.isEmpty()) {
        Text(
            result.message ?: stringResource(R.string.db_empty),
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    val header = MaterialTheme.colorScheme.surfaceContainerHigh
    val line = MaterialTheme.colorScheme.outlineVariant
    val scroll = rememberScrollState()
    val width = 150.dp * result.columns.size.coerceAtLeast(1)
    Box(Modifier.fillMaxSize().horizontalScroll(scroll)) {
        LazyColumn(Modifier.width(width).fillMaxHeight()) {
            item {
                Row(Modifier.fillMaxWidth().background(header)) {
                    result.columns.forEach { column ->
                        Text(
                            column,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.width(150.dp).padding(8.dp),
                        )
                    }
                }
            }
            items(result.rows) { row ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = onRowClick != null) { onRowClick?.invoke(row) }
                        .background(line.copy(alpha = 0.12f)),
                ) {
                    row.forEach { cell ->
                        Text(
                            cell ?: "NULL",
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (cell == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(150.dp).padding(8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SqlPanel(ui: DbUiState, onSql: (String) -> Unit, onRun: () -> Unit) {
    val table = ui.table?.let { quoteForExample(it) } ?: "table"
    val examples = listOf(
        stringResource(R.string.db_sql_example_select) to "SELECT * FROM $table LIMIT 200;",
        stringResource(R.string.db_sql_example_count) to "SELECT COUNT(*) FROM $table;",
        stringResource(R.string.db_sql_example_tables) to "SELECT name, sql FROM sqlite_master WHERE type = 'table';",
    )
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = ui.sql,
            onValueChange = onSql,
            label = { Text(stringResource(R.string.db_sql)) },
            placeholder = { Text(stringResource(R.string.db_sql_hint)) },
            minLines = 3,
            maxLines = 7,
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            examples.forEach { (label, sql) ->
                FilterChip(
                    selected = ui.sql.trim() == sql,
                    onClick = { onSql(sql) },
                    label = { Text(label) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onRun, enabled = ui.sql.isNotBlank()) { Text(stringResource(R.string.db_run)) }
            if (ui.sqlTimeMs > 0 || ui.result != null) {
                Text(
                    when {
                        ui.result == null -> ""
                        ui.result.columns.isNotEmpty() -> stringResource(R.string.db_sql_rows_time, ui.result.rows.size, ui.sqlTimeMs)
                        else -> stringResource(R.string.db_sql_ok_time, ui.sqlTimeMs)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (ui.error != null) {
            Text(ui.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        if (ui.result != null) {
            Box(Modifier.fillMaxWidth().weight(1f)) {
                ResultGrid(ui.result)
            }
        }
    }
}

private fun quoteForExample(name: String): String = "\"" + name.replace("\"", "\"\"") + "\""

@Composable
private fun AddRowDialog(
    columns: List<DbColumn>,
    onSave: (Map<String, String?>) -> Unit,
    onDismiss: () -> Unit,
) {
    val fields = columns.filter { it.name != "_rowid_" && it.name != "rowid" }
    var values by remember { mutableStateOf(fields.associate { it.name to "" }) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.db_add_row)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                fields.forEach { column ->
                    OutlinedTextField(
                        value = values[column.name].orEmpty(),
                        onValueChange = { text -> values = values + (column.name to text) },
                        label = { Text(if (column.type.isBlank()) column.name else "${column.name} · ${column.type}") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val data = fields.associate { column ->
                    val text = values[column.name].orEmpty()
                    column.name to text.ifEmpty { null }
                }
                onSave(data)
            }) { Text(stringResource(R.string.common_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
    )
}

@Composable
private fun EditRowDialog(
    columns: List<String>,
    values: List<String?>,
    onSave: (Map<String, String?>) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val fields = columns.indices.filter { columns[it] != "_rowid_" && columns[it] != "rowid" }
    var edits by remember { mutableStateOf(fields.map { indices -> values.getOrNull(indices).orEmpty() }) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.db_edit_row)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                fields.forEachIndexed { index, columnIndex ->
                    OutlinedTextField(
                        value = edits.getOrElse(index) { "" },
                        onValueChange = { text ->
                            edits = edits.toMutableList().also { it[index] = text }
                        },
                        label = { Text(columns[columnIndex]) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val updated = fields.mapIndexed { pos, index ->
                    val original = values.getOrNull(index)
                    val value = edits.getOrElse(pos) { "" }
                    columns[index] to (if (original == null && value.isEmpty()) null else value)
                }.toMap()
                onSave(updated)
            }) { Text(stringResource(R.string.common_save)) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) { Text(stringResource(R.string.common_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
            }
        },
    )
}
