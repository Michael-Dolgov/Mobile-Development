package com.example.game2048.ui

import android.app.Dialog
import android.content.DialogInterface
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.example.game2048.R
import com.example.game2048.history.GameHistoryRepository
import com.example.game2048.history.GameHistoryWriter
import com.example.game2048.history.GameResult
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.concurrent.Executors

class StatsDialog : DialogFragment() {
    private var activeAdapter: GameHistoryAdapter? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = MaterialAlertDialogBuilder(requireContext())
        val content = LayoutInflater.from(builder.context).inflate(R.layout.dialog_game_history, null)
        val list = content.findViewById<ListView>(R.id.historyList)
        val status = content.findViewById<TextView>(R.id.historyStatus)
        val adapter = GameHistoryAdapter(builder.context)
        activeAdapter = adapter
        list.emptyView = status
        list.adapter = adapter

        val repository = GameHistoryRepository.get(requireContext())
        val history = builder.setTitle(R.string.history_title)
            .setView(content)
            .setNegativeButton(R.string.close, null)
            .setPositiveButton(R.string.history_add, null)
            .create()

        fun refresh(showNewest: Boolean = false, change: (GameHistoryWriter.() -> Boolean)? = null) {
            list.isEnabled = false
            history.getButton(DialogInterface.BUTTON_POSITIVE)?.isEnabled = false
            databaseWorker.execute {
                val error = try {
                    if (change?.invoke(repository) == false) R.string.history_missing else null
                } catch (e: SQLiteException) {
                    Log.e("GameHistory", "Cannot write game history", e)
                    R.string.history_write_error
                }
                val cursor = try {
                    repository.queryHistory()
                } catch (e: SQLiteException) {
                    Log.e("GameHistory", "Cannot read game history", e)
                    null
                }
                mainThread.post {
                    if (activeAdapter !== adapter) {
                        cursor?.close()
                        return@post
                    }
                    status.setText(if (cursor == null) R.string.history_error else R.string.history_empty)
                    adapter.changeCursor(cursor)
                    list.isEnabled = true
                    history.getButton(DialogInterface.BUTTON_POSITIVE)?.isEnabled = true
                    if (error != null) Toast.makeText(content.context, error, Toast.LENGTH_SHORT).show()
                    if (showNewest && error == null && cursor != null) list.setSelection(0)
                }
            }
        }

        fun openEditor(row: GameResult? = null, delete: Boolean = false) {
            val manager = childFragmentManager
            if (!manager.isStateSaved && manager.findFragmentByTag(GameResultDialog.REQUEST) == null) {
                GameResultDialog.create(row, delete).showNow(manager, GameResultDialog.REQUEST)
            }
        }

        history.setOnShowListener {
            // Keep the list open while the result dialog is displayed.
            history.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener { openEditor() }
        }
        list.setOnItemClickListener { _, _, position, _ -> openEditor(adapter.resultAt(position)) }
        list.setOnItemLongClickListener { _, _, position, _ ->
            openEditor(adapter.resultAt(position), delete = true)
            true
        }
        childFragmentManager.setFragmentResultListener(GameResultDialog.REQUEST, this) { _, data ->
            val id = data.getLong(GameResultDialog.ID)
            val tile = data.getInt(GameResultDialog.TILE)
            when {
                data.getBoolean(GameResultDialog.DELETE) -> refresh { deleteById(id) }
                id == 0L -> refresh(showNewest = true) { insertResult(System.currentTimeMillis(), tile) > 0 }
                else -> refresh { updateResult(GameResult(id, data.getLong(GameResultDialog.FINISHED), tile)) }
            }
        }
        refresh()
        return history
    }

    override fun onDestroyView() {
        activeAdapter?.changeCursor(null)
        activeAdapter = null
        super.onDestroyView()
    }

    private companion object {
        val databaseWorker = Executors.newSingleThreadExecutor()
        val mainThread = Handler(Looper.getMainLooper())
    }
}
