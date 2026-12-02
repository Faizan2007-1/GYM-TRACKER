package com.gymtracker.app.ui.dashboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import androidx.core.content.ContextCompat
import com.gymtracker.app.R
import kotlin.math.max
import kotlin.math.min

/** Seven bars (Mon-Sun) showing how many workouts were finished each day this week. */
class WeeklyBarsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val labels = listOf("M", "T", "W", "T", "F", "S", "S")
    private var counts: List<Int> = List(7) { 0 }
    private var todayIndex = -1

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.card_alt)
    }
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.accent)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_secondary)
        textAlign = Paint.Align.CENTER
        textSize = sp(12f)
    }
    private val todayLabelPaint = Paint(labelPaint).apply {
        color = ContextCompat.getColor(context, R.color.accent)
        isFakeBoldText = true
    }
    private val countPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textAlign = Paint.Align.CENTER
        textSize = sp(12f)
        isFakeBoldText = true
    }
    private val rect = RectF()

    /** [counts] must contain 7 values, Monday first. */
    fun setData(counts: List<Int>, todayIndex: Int) {
        this.counts = if (counts.size == 7) counts else List(7) { 0 }
        this.todayIndex = todayIndex
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val slotWidth = width / 7f
        val barWidth = min(slotWidth * 0.5f, 28f * density)
        val chartTop = 20f * density
        val chartBottom = height - 24f * density
        val chartHeight = chartBottom - chartTop
        val maxCount = max(counts.max(), 1)

        for (i in 0 until 7) {
            val centerX = slotWidth * i + slotWidth / 2f
            val left = centerX - barWidth / 2f
            val right = centerX + barWidth / 2f
            val radius = barWidth / 2f

            // Background track
            rect.set(left, chartTop, right, chartBottom)
            canvas.drawRoundRect(rect, radius, radius, trackPaint)

            // Filled part (at least one bar-width tall so it stays rounded)
            val count = counts[i]
            if (count > 0) {
                val fillHeight = max(chartHeight * count / maxCount, barWidth)
                val fillTop = chartBottom - fillHeight
                rect.set(left, fillTop, right, chartBottom)
                canvas.drawRoundRect(rect, radius, radius, barPaint)
                canvas.drawText(count.toString(), centerX, fillTop - 4f * density, countPaint)
            }

            val paint = if (i == todayIndex) todayLabelPaint else labelPaint
            canvas.drawText(labels[i], centerX, height - 6f * density, paint)
        }
    }

    private fun sp(value: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)
}
