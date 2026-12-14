package com.example.game2048.online

import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

internal data class OnlineStats(val leaders: List<PlayerScore>, val gamesCount: Int)

internal class OnlineStatsRepository(private val api: StatsApi) {
    suspend fun load(): OnlineStats = coroutineScope {
        val leaders: Deferred<List<PlayerScore>> = async { api.getLeaderboard() }
        val games: Deferred<GamesCount> = async { api.getGamesCount() }
        OnlineStats(leaders.await().sortedByDescending { it.score }, games.await().count)
    }
}
