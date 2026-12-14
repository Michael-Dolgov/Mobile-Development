package com.example.game2048.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.graphics.Canvas
import android.graphics.Picture
import android.graphics.Rect
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.TextView
import com.example.game2048.R
import com.example.game2048.game.TileTransition

/** Draws the old tiles over their slots while the real views already hold the new values. */
internal class SwipeAnimation(
    private val board: ViewGroup,
    private val tiles: List<TextView>,
    private val move: TileTransition,
    private val onFinished: () -> Unit,
) {
    private val slots = tiles.map { tile ->
        Rect(0, 0, tile.width, tile.height).also { board.offsetDescendantRectToMyCoords(tile, it) }
    }
    private val emptySlot = requireNotNull(board.context.getDrawable(R.drawable.tile_empty)).mutate()
    private val pictures = mutableMapOf<Triple<Int, Int, Int>, Picture>()
    private val sprites = move.travels.filter { it.from != it.to || it.to in move.merged }.map {
        val tile = tiles[it.from]
        val picture = pictures.getOrPut(Triple(move.before[it.from], tile.width, tile.height)) {
            Picture().apply {
                tile.draw(beginRecording(tile.width, tile.height))
                endRecording()
            }
        }
        Sprite(slots[it.from], slots[it.to], picture)
    }
    private val affected = (move.travels.filter { it.from != it.to }.flatMap { listOf(it.from, it.to) } +
        move.spawned).distinct()
    private val slideMs = board.resources.getInteger(R.integer.tile_slide_ms)
    private val settleMs = board.resources.getInteger(R.integer.tile_settle_ms)
    private var sliding = true
    private var slideFraction = 0f
    private val animator = ValueAnimator.ofInt(0, slideMs + settleMs).apply {
        duration = (slideMs + settleMs).toLong()
        interpolator = LinearInterpolator()
        addUpdateListener { frame(it.animatedValue as Int) }
        addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                restore()
                onFinished()
            }
        })
    }

    fun start() {
        affected.forEach { tiles[it].alpha = 0f }
        animator.start()
    }

    fun cancel() {
        animator.removeAllListeners()
        animator.cancel()
        restore()
    }

    private fun restore() {
        for (index in affected) {
            tiles[index].apply {
                alpha = 1f
                scaleX = 1f
                scaleY = 1f
            }
        }
        board.invalidate()
    }

    private fun frame(elapsed: Int) {
        if (elapsed < slideMs) {
            val remaining = 1f - elapsed.toFloat() / slideMs
            slideFraction = 1f - remaining * remaining
        } else {
            if (sliding) {
                sliding = false
                affected.forEach { tiles[it].alpha = 1f }
            }
            val t = (elapsed - slideMs).toFloat() / settleMs
            val pop = 1f + 0.32f * t * (1f - t)
            for (index in move.merged) tiles[index].apply {
                scaleX = pop
                scaleY = pop
            }
            tiles[move.spawned].apply {
                val remaining = 1f - t
                scaleX = 1f - 0.38f * remaining * remaining
                scaleY = scaleX
                alpha = 1f - remaining * remaining
            }
        }
        board.invalidate()
    }

    fun drawSlots(canvas: Canvas) {
        for (index in affected) {
            emptySlot.bounds = slots[index]
            emptySlot.draw(canvas)
        }
    }

    fun drawSlidingTiles(canvas: Canvas) {
        if (!sliding) return
        for ((from, to, picture) in sprites) {
            val x = from.left + (to.left - from.left) * slideFraction
            val y = from.top + (to.top - from.top) * slideFraction
            val save = canvas.save()
            canvas.translate(x, y)
            canvas.drawPicture(picture)
            canvas.restoreToCount(save)
        }
    }

    private data class Sprite(val from: Rect, val to: Rect, val picture: Picture)
}
