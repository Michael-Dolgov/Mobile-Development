package com.example.game2048.history

/** Persistent game number, completion time (Unix milliseconds), and largest tile. */
data class GameResult(val id: Long, val finishedAtMillis: Long, val maxTile: Int)
