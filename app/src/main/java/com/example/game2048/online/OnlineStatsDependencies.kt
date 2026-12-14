package com.example.game2048.online

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.game2048.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

internal object OnlineStatsDependencies {
    private val repository by lazy {
        val api = Retrofit.Builder()
            .baseUrl(BuildConfig.ONLINE_STATS_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StatsApi::class.java)
        OnlineStatsRepository(api)
    }

    val factory = viewModelFactory {
        initializer { OnlineStatsViewModel(repository) }
    }
}
