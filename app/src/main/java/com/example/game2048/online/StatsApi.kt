package com.example.game2048.online

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET

internal data class PlayerScore(
    @SerializedName("name") val name: String,
    @SerializedName("score") val score: Int,
)

internal data class GamesCount(@SerializedName("count") val count: Int)

internal interface StatsApi {
    @GET("api/leaderboard.json")
    suspend fun getLeaderboard(): List<PlayerScore>

    @GET("api/games-count.json")
    suspend fun getGamesCount(): GamesCount
}
