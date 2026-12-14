package com.example.game2048.ui

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.example.game2048.R
import com.example.game2048.online.OnlineStatsDependencies
import com.example.game2048.online.OnlineStatsState
import com.example.game2048.online.OnlineStatsViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class OnlineStatsDialog : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = MaterialAlertDialogBuilder(requireContext())
        val content = LayoutInflater.from(builder.context).inflate(R.layout.dialog_online_stats, null)
        val progress = content.findViewById<View>(R.id.onlineStatsProgress)
        val count = content.findViewById<TextView>(R.id.onlineStatsCount)
        val leaders = content.findViewById<TextView>(R.id.onlineStatsLeaders)
        val retry = content.findViewById<View>(R.id.onlineStatsRetry)
        val model = ViewModelProvider(this, OnlineStatsDependencies.factory)[OnlineStatsViewModel::class.java]
        retry.setOnClickListener { model.reload() }
        model.state.observe(this) { state ->
            progress.isVisible = state is OnlineStatsState.Loading
            leaders.isVisible = state is OnlineStatsState.Ready
            retry.isVisible = state is OnlineStatsState.Failed
            when (state) {
                OnlineStatsState.Loading -> count.setText(R.string.online_stats_loading)
                OnlineStatsState.Failed -> count.setText(R.string.online_stats_error)
                is OnlineStatsState.Ready -> {
                    count.text = getString(R.string.online_stats_count, state.stats.gamesCount)
                    leaders.text = if (state.stats.leaders.isEmpty()) getString(R.string.online_stats_empty)
                    else state.stats.leaders.mapIndexed { i, player ->
                        getString(R.string.online_stats_row, i + 1, player.name, player.score)
                    }.joinToString("\n")
                }
            }
        }
        return builder.setTitle(R.string.online_stats_title)
            .setView(content)
            .setPositiveButton(R.string.close, null)
            .create()
    }
}
