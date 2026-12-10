package com.example.game2048.history

import android.content.Context
import android.database.Cursor
import androidx.annotation.WorkerThread
import com.example.game2048.history.db.GameHistoryDbHelper

interface GameHistoryReader {
    /** Caller owns the returned cursor until it is handed to CursorAdapter. */
    @WorkerThread fun queryHistory(): Cursor
    @WorkerThread fun findById(id: Long): GameResult?
}

interface GameHistoryWriter {
    @WorkerThread fun insertResult(finishedAtMillis: Long, maxTile: Int): Long
    @WorkerThread fun updateResult(result: GameResult): Boolean
    @WorkerThread fun deleteById(id: Long): Boolean
}

/** All screens share one helper. SQL and the schema live in history.db. */
class GameHistoryRepository private constructor(db: GameHistoryDbHelper) :
    GameHistoryReader by db, GameHistoryWriter by db {
    companion object {
        private var instance: GameHistoryRepository? = null

        @Synchronized fun get(context: Context): GameHistoryRepository =
            instance ?: GameHistoryRepository(GameHistoryDbHelper(context)).also { instance = it }
    }
}
