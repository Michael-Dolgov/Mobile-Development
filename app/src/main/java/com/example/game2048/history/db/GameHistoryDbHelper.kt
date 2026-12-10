package com.example.game2048.history.db

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns
import com.example.game2048.history.GameHistoryReader
import com.example.game2048.history.GameHistoryWriter
import com.example.game2048.history.GameResult
import com.example.game2048.history.db.GameResultsTable.FINISHED
import com.example.game2048.history.db.GameResultsTable.ID
import com.example.game2048.history.db.GameResultsTable.NAME
import com.example.game2048.history.db.GameResultsTable.TILE

internal object GameResultsTable {
    const val NAME = "game_results"
    const val ID = BaseColumns._ID
    const val FINISHED = "finished_at"
    const val TILE = "max_tile"
    val projection get() = arrayOf(ID, FINISHED, TILE)
}

internal class GameHistoryDbHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION),
    GameHistoryReader, GameHistoryWriter {

    companion object {
        const val DATABASE_NAME = "game_history.db"
        private const val DATABASE_VERSION = 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $NAME (
                $ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $FINISHED INTEGER NOT NULL,
                $TILE INTEGER NOT NULL CHECK ($TILE >= 2 AND ($TILE & ($TILE - 1)) = 0)
            )
        """.trimIndent())

        // SQLiteOpenHelper runs onCreate in a transaction, once per database.
        val seed = "INSERT INTO $NAME ($FINISHED, $TILE) VALUES (strftime('%s', ?) * 1000, ?)"
        db.execSQL(seed, arrayOf<Any>("2026-11-30 12:00:00", 256))
        db.execSQL(seed, arrayOf<Any>("2026-12-01 12:00:00", 128))
        db.execSQL(seed, arrayOf<Any>("2026-12-02 12:00:00", 512))
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Version 1 has no earlier schema. Require an explicit, non-destructive migration.
        throw SQLiteException("Missing game history migration: $oldVersion -> $newVersion")
    }

    override fun insertResult(finishedAtMillis: Long, maxTile: Int): Long =
        writableDatabase.insertOrThrow(NAME, null, GameResultMapper.values(finishedAtMillis, maxTile))

    override fun queryHistory(): Cursor {
        val cursor = readableDatabase.query(
            NAME, GameResultsTable.projection, null, null, null, null, "$FINISHED DESC, $ID DESC"
        )
        try {
            cursor.count // Load the first cursor window on the worker thread.
            return cursor
        } catch (e: Exception) {
            cursor.close()
            throw e
        }
    }

    override fun findById(id: Long): GameResult? =
        readableDatabase.query(
            NAME, GameResultsTable.projection, "$ID = ?", arrayOf(id.toString()), null, null, null
        ).use { if (it.moveToFirst()) GameResultMapper.fromCurrentRow(it) else null }

    override fun updateResult(result: GameResult): Boolean =
        writableDatabase.update(
            NAME, GameResultMapper.values(result.finishedAtMillis, result.maxTile),
            "$ID = ?", arrayOf(result.id.toString())
        ) == 1

    override fun deleteById(id: Long): Boolean =
        writableDatabase.delete(NAME, "$ID = ?", arrayOf(id.toString())) == 1
}
