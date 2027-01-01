package dev.cluvex.strata.core.db

import android.database.sqlite.SQLiteDatabase
import java.io.File
import java.util.Locale

data class DbColumn(
    val name: String,
    val type: String,
    val notNull: Boolean = false,
    val defaultValue: String? = null,
    val primaryKey: Boolean = false,
) {
    val primaryKeyOrder: Int get() = if (primaryKey) 1 else 0
}

data class DbIndex(
    val name: String,
    val columns: List<String>,
    val unique: Boolean = false,
    val sql: String = "",
    val table: String = "",
)

data class DbTrigger(val name: String, val sql: String, val table: String = "")

enum class DbFilterKind { CONTAINS, EQUALS, GREATER, GREATER_EQUAL, LESS, LESS_EQUAL, STARTS, ENDS }

data class DbColumnInfo(
    val name: String,
    val type: String,
    val notNull: Boolean = false,
    val defaultValue: String? = null,
    val primaryKey: Boolean = false,
)

data class DbTableInfo(
    val name: String,
    val sql: String,
    val isView: Boolean = false,
    val rows: Int = -1,
    val columnCount: Int = -1,
)

data class DbResult(
    val columns: List<String>,
    val rows: List<List<String?>>,
    val message: String? = null,
)

object DatabaseEditor {

    fun open(path: String, writable: Boolean = true): SQLiteDatabase {
        val file = File(path)
        val flags = if (writable && file.canWrite()) {
            SQLiteDatabase.OPEN_READWRITE
        } else {
            SQLiteDatabase.OPEN_READONLY
        }
        return SQLiteDatabase.openDatabase(path, null, flags)
    }

    fun quote(name: String): String = "\"" + name.replace("\"", "\"\"") + "\""

    fun tables(db: SQLiteDatabase): List<DbTableInfo> {
        val out = ArrayList<DbTableInfo>()
        db.rawQuery(
            "SELECT name, COALESCE(sql, ''), type FROM sqlite_master WHERE type IN ('table', 'view') AND name NOT LIKE 'sqlite_%' ORDER BY name",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                val name = c.getString(0)
                val view = c.getString(2) == "view"
                val columns = runCatching { columns(db, name).size }.getOrDefault(-1)
                val rows = if (view) -1 else runCatching {
                    db.rawQuery("SELECT COUNT(*) FROM ${quote(name)}", null).use { cc -> if (cc.moveToFirst()) cc.getInt(0) else 0 }
                }.getOrDefault(-1)
                out += DbTableInfo(name, c.getString(1), view, rows, columns)
            }
        }
        return out
    }

    fun columns(db: SQLiteDatabase, table: String): List<DbColumn> {
        val out = ArrayList<DbColumn>()
        db.rawQuery("PRAGMA table_info(${quote(table)})", null).use { c ->
            while (c.moveToNext()) {
                val nameIndex = c.getColumnIndex("name")
                val typeIndex = c.getColumnIndex("type")
                val notNullIndex = c.getColumnIndex("notnull")
                val defaultIndex = c.getColumnIndex("dflt_value")
                val pkIndex = c.getColumnIndex("pk")
                if (nameIndex >= 0) {
                    out += DbColumn(
                        name = c.getString(nameIndex),
                        type = if (typeIndex >= 0) c.getString(typeIndex) ?: "" else "",
                        notNull = notNullIndex >= 0 && c.getInt(notNullIndex) != 0,
                        defaultValue = if (defaultIndex >= 0 && !c.isNull(defaultIndex)) c.getString(defaultIndex) else null,
                        primaryKey = pkIndex >= 0 && c.getInt(pkIndex) != 0,
                    )
                }
            }
        }
        return out
    }

    fun indexes(db: SQLiteDatabase, table: String): List<DbIndex> {
        val out = ArrayList<DbIndex>()
        runCatching {
            db.rawQuery(
                "SELECT name, COALESCE(sql, ''), \"unique\" FROM sqlite_master WHERE type = 'index' AND tbl_name = ? ORDER BY name",
                arrayOf(table),
            ).use { c ->
                while (c.moveToNext()) {
                    val name = c.getString(0)
                    val sql = c.getString(1) ?: ""
                    val unique = c.getInt(2) != 0
                    val cols = ArrayList<String>()
                    runCatching {
                        db.rawQuery("PRAGMA index_info(${quote(name)})", null).use { ic ->
                            while (ic.moveToNext()) {
                                val col = ic.getColumnIndex("name")
                                if (col >= 0 && !ic.isNull(col)) cols += ic.getString(col)
                            }
                        }
                    }
                    out += DbIndex(name, cols, unique, sql, table)
                }
            }
        }
        return out
    }

    fun triggers(db: SQLiteDatabase, table: String): List<DbTrigger> {
        val out = ArrayList<DbTrigger>()
        runCatching {
            db.rawQuery(
                "SELECT name, COALESCE(sql, '') FROM sqlite_master WHERE type = 'trigger' AND tbl_name = ? ORDER BY name",
                arrayOf(table),
            ).use { c ->
                while (c.moveToNext()) out += DbTrigger(c.getString(0), c.getString(1) ?: "", table)
            }
        }
        return out
    }

    fun allIndexes(db: SQLiteDatabase): List<DbIndex> {
        val names = ArrayList<String>()
        runCatching {
            db.rawQuery(
                "SELECT DISTINCT tbl_name FROM sqlite_master WHERE type = 'index' AND tbl_name NOT LIKE 'sqlite_%' ORDER BY tbl_name",
                null,
            ).use { c -> while (c.moveToNext()) names += c.getString(0) }
        }
        return names.flatMap { indexes(db, it) }.sortedWith(compareBy({ it.table.lowercase() }, { it.name.lowercase() }))
    }

    fun allTriggers(db: SQLiteDatabase): List<DbTrigger> {
        val out = ArrayList<DbTrigger>()
        runCatching {
            db.rawQuery(
                "SELECT name, COALESCE(sql, ''), tbl_name FROM sqlite_master WHERE type = 'trigger' ORDER BY tbl_name, name",
                null,
            ).use { c ->
                while (c.moveToNext()) out += DbTrigger(c.getString(0), c.getString(1) ?: "", c.getString(2) ?: "")
            }
        }
        return out
    }

    fun readTable(
        db: SQLiteDatabase,
        table: String,
        limit: Int = 200,
        offset: Int = 0,
        filterColumn: String? = null,
        filterValue: String = "",
        filterKind: DbFilterKind = DbFilterKind.CONTAINS,
        columns: List<DbColumn> = emptyList(),
    ): DbResult {
        val (where, args) = buildFilter(columns, filterColumn, filterValue, filterKind)
        val tail = "$where LIMIT $limit OFFSET $offset"
        val withRowId = runCatching {
            query(db, "SELECT rowid AS _rowid_, * FROM ${quote(table)}$tail", limit, args)
        }.getOrNull()
        if (withRowId != null && withRowId.columns.isNotEmpty()) return withRowId
        return query(db, "SELECT * FROM ${quote(table)}$tail", limit, args)
    }

    fun countRows(
        db: SQLiteDatabase,
        table: String,
        filterColumn: String? = null,
        filterValue: String = "",
        filterKind: DbFilterKind = DbFilterKind.CONTAINS,
        columns: List<DbColumn> = emptyList(),
    ): Int {
        val (where, args) = buildFilter(columns, filterColumn, filterValue, filterKind)
        return db.rawQuery("SELECT COUNT(*) FROM ${quote(table)}$where", args).use { c ->
            if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    private fun buildFilter(
        columns: List<DbColumn>,
        filterColumn: String?,
        filterValue: String,
        kind: DbFilterKind,
    ): Pair<String, Array<String>?> {
        if (filterValue.isEmpty() || columns.isEmpty()) return "" to null
        val comparator = when (kind) {
            DbFilterKind.CONTAINS, DbFilterKind.STARTS, DbFilterKind.ENDS -> "LIKE"
            DbFilterKind.EQUALS -> "="
            DbFilterKind.GREATER -> ">"
            DbFilterKind.GREATER_EQUAL -> ">="
            DbFilterKind.LESS -> "<"
            DbFilterKind.LESS_EQUAL -> "<="
        }
        val pattern = when (kind) {
            DbFilterKind.CONTAINS -> "%$filterValue%"
            DbFilterKind.STARTS -> "$filterValue%"
            DbFilterKind.ENDS -> "%$filterValue"
            else -> filterValue
        }
        if (filterColumn != null) {
            val name = columns.firstOrNull { it.name == filterColumn }?.name ?: return "" to null
            return " WHERE ${quote(name)} $comparator ?" to arrayOf(pattern)
        }
        val clause = columns.joinToString(" OR ") { "${quote(it.name)} $comparator ?" }
        return " WHERE ($clause)" to Array(columns.size) { pattern }
    }

    fun query(db: SQLiteDatabase, sql: String, limit: Int = 500, args: Array<String>? = null): DbResult {
        val cursor = db.rawQuery(sql, args)
        cursor.use { c ->
            val columns = c.columnNames.toList()
            val rows = ArrayList<List<String?>>()
            while (c.moveToNext() && rows.size < limit) {
                rows += columns.indices.map { i -> readCell(c, i) }
            }
            return DbResult(columns, rows)
        }
    }

    private fun readCell(cursor: android.database.Cursor, index: Int): String? {
        return when (cursor.getType(index)) {
            android.database.Cursor.FIELD_TYPE_NULL -> null
            android.database.Cursor.FIELD_TYPE_BLOB -> {
                val bytes = cursor.getBlob(index)
                val hex = bytes.joinToString("") { String.format(Locale.US, "%02X", it.toInt() and 0xFF) }
                "x'$hex'"
            }
            android.database.Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(index).toString()
            android.database.Cursor.FIELD_TYPE_FLOAT -> cursor.getDouble(index).toString()
            else -> cursor.getString(index)
        }
    }

    private fun bindValue(statement: android.database.sqlite.SQLiteProgram, index: Int, value: String?) {
        if (value == null) {
            statement.bindNull(index)
        } else if (value.length >= 3 && value.startsWith("x'", ignoreCase = true) && value.endsWith("'")) {
            val hex = value.substring(2, value.length - 1).filterNot { it.isWhitespace() }
            if (hex.length % 2 == 0 && hex.all { it in "0123456789abcdefABCDEF" }) {
                val bytes = ByteArray(hex.length / 2) { i -> hex.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
                statement.bindBlob(index, bytes)
            } else {
                statement.bindString(index, value)
            }
        } else {
            statement.bindString(index, value)
        }
    }

    fun execute(db: SQLiteDatabase, sql: String): DbResult {
        val trimmed = sql.trim()
        if (trimmed.isEmpty()) return DbResult(emptyList(), emptyList())
        val upper = trimmed.uppercase()
        val returnsRows = upper.startsWith("SELECT") || upper.startsWith("WITH") || upper.startsWith("PRAGMA") || upper.startsWith("EXPLAIN")
        if (returnsRows) return query(db, trimmed)
        db.execSQL(trimmed)
        return DbResult(emptyList(), emptyList(), "OK")
    }

    fun rowIdOf(db: SQLiteDatabase, table: String): Boolean = runCatching {
        db.rawQuery("SELECT rowid FROM ${quote(table)} LIMIT 1", null).use { it.moveToFirst() || it.count == 0 }
    }.getOrDefault(false)

    fun updateRow(db: SQLiteDatabase, table: String, rowId: String, values: Map<String, String?>, rowIdColumn: String = "rowid"): Int {
        if (values.isEmpty()) return 0
        val assignments = values.keys.joinToString(", ") { "${quote(it)} = ?" }
        val args = values.values.map { it }.toTypedArray() + rowId
        return db.compileStatement("UPDATE ${quote(table)} SET $assignments WHERE ${quote(rowIdColumn)} = ?").use { statement ->
            values.values.forEachIndexed { index, value ->
                bindValue(statement, index + 1, value)
            }
            statement.bindString(values.size + 1, rowId)
            statement.executeUpdateDelete()
        }
    }

    fun deleteRow(db: SQLiteDatabase, table: String, rowId: String, rowIdColumn: String = "rowid"): Int =
        db.delete(quote(table), "${quote(rowIdColumn)} = ?", arrayOf(rowId))

    fun insertRow(db: SQLiteDatabase, table: String, values: Map<String, String?>): Long {
        if (values.isEmpty()) {
            return db.compileStatement("INSERT INTO ${quote(table)} DEFAULT VALUES").use { it.executeInsert() }
        }
        val columns = values.keys.joinToString(", ") { quote(it) }
        val placeholders = values.keys.joinToString(", ") { "?" }
        return db.compileStatement("INSERT INTO ${quote(table)} ($columns) VALUES ($placeholders)").use { statement ->
            values.values.forEachIndexed { index, value ->
                bindValue(statement, index + 1, value)
            }
            statement.executeInsert()
        }
    }
}
