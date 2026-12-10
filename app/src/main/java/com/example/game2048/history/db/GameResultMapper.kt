package com.example.game2048.history.db

import android.content.ContentValues
import android.database.Cursor
import com.example.game2048.history.GameResult

internal object GameResultMapper {
    fun fromCurrentRow(cursor: Cursor): GameResult = with(GameResultsTable) {
        GameResult(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(ID)),
            finishedAtMillis = cursor.getLong(cursor.getColumnIndexOrThrow(FINISHED)),
            maxTile = cursor.getInt(cursor.getColumnIndexOrThrow(TILE))
        )
    }

    fun values(finishedAtMillis: Long, maxTile: Int) = ContentValues(2).apply {
        require(maxTile >= 2 && (maxTile and (maxTile - 1)) == 0) { "Expected a 2048 tile" }
        put(GameResultsTable.FINISHED, finishedAtMillis)
        put(GameResultsTable.TILE, maxTile)
    }
}
