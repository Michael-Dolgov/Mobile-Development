package com.example.game2048.ui

import android.content.Context
import android.database.Cursor
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CursorAdapter
import android.widget.TextView
import com.example.game2048.R
import com.example.game2048.history.GameResult
import com.example.game2048.history.db.GameResultMapper
import java.text.DateFormat
import java.util.Date

internal class GameHistoryAdapter(context: Context) : CursorAdapter(context, null, 0) {
    private val dateFormat = DateFormat.getDateInstance(
        DateFormat.MEDIUM, context.resources.configuration.locales[0]
    )

    private class Cells(row: View) {
        val number: TextView = row.findViewById(R.id.gameNumber)
        val date: TextView = row.findViewById(R.id.gameDate)
        val tile: TextView = row.findViewById(R.id.maxTile)
    }

    fun resultAt(position: Int): GameResult =
        GameResultMapper.fromCurrentRow(getItem(position) as Cursor)

    override fun newView(context: Context, cursor: Cursor, parent: ViewGroup): View =
        LayoutInflater.from(context).inflate(R.layout.item_result, parent, false).apply { tag = Cells(this) }

    override fun bindView(view: View, context: Context, cursor: Cursor) {
        val game = GameResultMapper.fromCurrentRow(cursor)
        with(view.tag as Cells) {
            number.text = context.getString(R.string.history_game_number, game.id)
            date.text = dateFormat.format(Date(game.finishedAtMillis))
            tile.text = context.getString(R.string.history_max_tile, game.maxTile)
        }
    }
}
