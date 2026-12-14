package com.example.game2048.ui

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import android.widget.TextView
import com.example.game2048.R
import com.example.game2048.game.Direction
import com.example.game2048.game.GameUiState.Companion.SIDE
import com.example.game2048.game.TileTransition
import kotlin.math.abs

/** Keeps the same sixteen views across renders and updates only changed cells. */
class GameBoardView(context: Context, attrs: AttributeSet?) : LinearLayout(context, attrs) {
    private val tiles = ArrayList<TextView>(SIDE * SIDE)
    private var previous: List<Int> = emptyList()
    private var swipeAnimation: SwipeAnimation? = null
    private var afterSwipe: (() -> Unit)? = null
    var onSwipe: (Direction) -> Unit = {}
    private val swipeThreshold = ViewConfiguration.get(context).scaledTouchSlop * 2
    private var startX = 0f
    private var startY = 0f
    private var tracking = false

    init {
        orientation = VERTICAL
        clipChildren = false
        isFocusable = true
        layoutDirection = View.LAYOUT_DIRECTION_LTR
        val gap = resources.getDimensionPixelSize(R.dimen.tile_gap)
        val inflater = LayoutInflater.from(context)
        repeat(SIDE) { rowIndex ->
            val row = LinearLayout(context).apply { clipChildren = false }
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

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (!isEnabled) return false
                startX = event.x
                startY = event.y
                tracking = true
                parent.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_POINTER_DOWN -> tracking = false
            MotionEvent.ACTION_UP -> {
                val dx = event.x - startX
                val dy = event.y - startY
                if (tracking && isEnabled) {
                    if (maxOf(abs(dx), abs(dy)) < swipeThreshold) performClick()
                    else if (abs(dx) >= abs(dy)) onSwipe(if (dx < 0) Direction.LEFT else Direction.RIGHT)
                    else onSwipe(if (dy < 0) Direction.UP else Direction.DOWN)
                }
                tracking = false
                parent.requestDisallowInterceptTouchEvent(false)
            }
            MotionEvent.ACTION_CANCEL -> {
                tracking = false
                parent.requestDisallowInterceptTouchEvent(false)
            }
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val direction = when (keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT -> Direction.LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT -> Direction.RIGHT
            KeyEvent.KEYCODE_DPAD_UP -> Direction.UP
            KeyEvent.KEYCODE_DPAD_DOWN -> Direction.DOWN
            else -> return super.onKeyDown(keyCode, event)
        }
        if (!isEnabled) return false
        onSwipe(direction)
        return true
    }

    fun render(cells: List<Int>, transition: TileTransition? = null) {
        require(cells.size == tiles.size)
        if (previous == cells) return
        finishSwipe()
        tiles.forEach { it.clearAnimation() }
        if (transition != null && previous == transition.before && cells === transition.after &&
            isShown && isLaidOut && tiles.all { it.width > 0 && it.height > 0 } && context.motionScale() > 0f) {
            swipeAnimation = SwipeAnimation(this, tiles, transition, ::onSwipeFinished)
        }
        cells.forEachIndexed { index, value ->
            if (previous.getOrNull(index) != value) updateTile(index, value)
        }
        previous = cells
        swipeAnimation?.start()
    }

    fun finishSwipe() {
        swipeAnimation?.cancel()
        onSwipeFinished()
    }

    fun whenSwipeEnds(action: () -> Unit) {
        if (swipeAnimation == null) action() else afterSwipe = action
    }

    private fun onSwipeFinished() {
        swipeAnimation = null
        val action = afterSwipe
        afterSwipe = null
        action?.invoke()
    }

    override fun dispatchDraw(canvas: Canvas) {
        swipeAnimation?.drawSlots(canvas)
        super.dispatchDraw(canvas)
        swipeAnimation?.drawSlidingTiles(canvas)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        if (changed) finishSwipe()
        super.onLayout(changed, left, top, right, bottom)
    }

    override fun onDetachedFromWindow() {
        finishSwipe()
        super.onDetachedFromWindow()
    }

    fun revealTiles() {
        finishSwipe()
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
