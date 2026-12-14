package com.example.game2048.online

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

internal sealed interface OnlineStatsState {
    data object Loading : OnlineStatsState
    data class Ready(val stats: OnlineStats) : OnlineStatsState
    data object Failed : OnlineStatsState
}

internal class OnlineStatsViewModel(private val repository: OnlineStatsRepository) : ViewModel() {
    private val current = MutableLiveData<OnlineStatsState>()
    val state: LiveData<OnlineStatsState> = current

    init {
        reload()
    }

    fun reload() {
        if (current.value == OnlineStatsState.Loading) return
        current.value = OnlineStatsState.Loading
        viewModelScope.launch {
            current.value = try {
                OnlineStatsState.Ready(repository.load())
            } catch (e: IOException) {
                failure(e)
            } catch (e: HttpException) {
                failure(e)
            } catch (e: JsonParseException) {
                failure(e)
            }
        }
    }

    private fun failure(error: Exception): OnlineStatsState {
        Log.w("OnlineStats", "Could not load online statistics", error)
        return OnlineStatsState.Failed
    }
}
