package com.example.game2048.ui

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.game2048.R
import com.example.game2048.history.GameResult
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** The arguments hold a snapshot of the row, independent of the list cursor. */
class GameResultDialog : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val args = requireArguments()
        val id = args.getLong(ID)
        val builder = MaterialAlertDialogBuilder(requireContext())
            .setNegativeButton(android.R.string.cancel, null)

        if (args.getBoolean(DELETE)) {
            return builder.setTitle(getString(R.string.history_delete_title, id))
                .setMessage(getString(R.string.history_max_tile, args.getInt(TILE)))
                .setPositiveButton(R.string.history_delete) { _, _ ->
                    parentFragmentManager.setFragmentResult(REQUEST, Bundle(args))
                }
                .create()
        }

        val current = args.getInt(TILE, 2)
        val tiles = ((1..11).map { 1 shl it } + current).distinct()
        val title = if (id == 0L) getString(R.string.history_choose_tile)
            else getString(R.string.history_edit_tile, id)
        return builder.setTitle(title)
            .setSingleChoiceItems(tiles.map { it.toString() }.toTypedArray(), tiles.indexOf(current), null)
            .setPositiveButton(R.string.history_save) { dialog, _ ->
                val selected = (dialog as AlertDialog).listView.checkedItemPosition
                val result = Bundle(args).apply { putInt(TILE, tiles[selected]) }
                parentFragmentManager.setFragmentResult(REQUEST, result)
            }
            .create()
    }

    companion object {
        const val REQUEST = "gameResult"
        const val ID = "id"
        const val FINISHED = "finishedAt"
        const val TILE = "tile"
        const val DELETE = "delete"

        fun create(row: GameResult? = null, delete: Boolean = false) = GameResultDialog().apply {
            arguments = Bundle().apply {
                if (row != null) {
                    putLong(ID, row.id)
                    putLong(FINISHED, row.finishedAtMillis)
                    putInt(TILE, row.maxTile)
                    putBoolean(DELETE, delete)
                }
            }
        }
    }
}
