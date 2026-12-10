package com.example.game2048.ui

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import android.widget.TextView
import com.example.game2048.R
import com.example.game2048.game.GameUiState.Companion.SIDE

/** Keeps the same sixteen views across renders and updates only changed cells. */
class GameBoardView(context: Context, attrs: AttributeSet?) : LinearLayout(context, attrs) {
    private val tiles = ArrayList<TextView>(SIDE * SIDE)
    private var previous: List<Int> = emptyList()

    init {
        orientation = VERTICAL
        layoutDirection = View.LAYOUT_DIRECTION_LTR
        val gap = resources.getDimensionPixelSize(R.dimen.tile_gap)
        val inflater = LayoutInflater.from(context)
        repeat(SIDE) { rowIndex ->
            val row = LinearLayout(context)
            addView(row, LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f).apply {
                if (rowIndex > 0) topMargin = gap
            })
            repeat(SIDE) { columnIndex ->
                val tile = inflater.inflate(R.layout.game_tile, row, false) as TextView
                if (columnIndex > 0) (tile.layoutParams as LayoutParams).leftMargin = gap
                row.addView(tile)
                tiles.add(tile)
            }
        }
    }

    fun render(cells: List<Int>) {
        require(cells.size == tiles.size)
        cells.forEachIndexed { index, value ->
            if (previous.getOrNull(index) != value) updateTile(index, value)
        }
        previous = cells
    }

    fun revealTiles() {
        val scale = context.motionScale()
        val step = resources.getInteger(R.integer.tile_step_ms)
        tiles.forEachIndexed { index, tile ->
            tile.clearAnimation()
            if ((previous.getOrNull(index) ?: 0) > 0 && scale > 0f) {
                val appear = AnimationUtils.loadAnimation(context, R.anim.tile_appear)
                appear.startOffset = (index / SIDE + index % SIDE) * step.toLong()
                appear.scaleCurrentDuration(scale)
                tile.startAnimation(appear)
            }
        }
    }

    private fun updateTile(index: Int, value: Int) = with(tiles[index]) {
        setBackgroundResource(when (value) {
            0 -> R.drawable.tile_empty
            2 -> R.drawable.tile_2
            4 -> R.drawable.tile_4
            8 -> R.drawable.tile_8
            16 -> R.drawable.tile_16
            32 -> R.drawable.tile_32
            64 -> R.drawable.tile_64
            128 -> R.drawable.tile_128
            256 -> R.drawable.tile_256
            512 -> R.drawable.tile_512
            1024 -> R.drawable.tile_1024
            else -> R.drawable.tile_2048
        })
        text = if (value == 0) "" else value.toString()
        setTextColor(context.getColor(if (value < 16) R.color.tile_text_light else R.color.tile_text_dark))
        importantForAccessibility = if (value == 0) IMPORTANT_FOR_ACCESSIBILITY_NO else IMPORTANT_FOR_ACCESSIBILITY_YES
        contentDescription = if (value == 0) null else resources.getString(
            R.string.tile_position, value, index / SIDE + 1, index % SIDE + 1,
        )
    }
}
