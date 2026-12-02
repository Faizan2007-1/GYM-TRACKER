package com.gymtracker.app.ui.progress

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.gymtracker.app.R
import com.gymtracker.app.utils.DateUtils
import com.gymtracker.app.utils.Formatters

/** A line chart of body weight over time, drawn with Canvas (no chart library needed). */
class WeightChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private var points: List<Pair<Long, Double>> = emptyList() // oldest -> newest

    private val accent = ContextCompat.getColor(context, R.color.accent)

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accent
        style = Paint.Style.STROKE
        strokeWidth = 3f * density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.divider)
        strokeWidth = 1f * density
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
    private val dotCenterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.card)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_secondary)
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 11f, resources.displayMetrics)
    }

    /** [data] holds (date, kg) pairs sorted from oldest to newest. */
    fun setData(data: List<Pair<Long, Double>>) {
        points = data
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val count = points.size
        if (count == 0) return

        val left = 44f * density
        val right = width - 16f * density
        val top = 12f * density
        val bottom = height - 30f * density
        val chartWidth = right - left
        val chartHeight = bottom - top

        // Value range with some padding so the line does not touch the edges
        val weights = points.map { it.second }
        var minWeight = weights.min()
        var maxWeight = weights.max()
        if (maxWeight - minWeight < 1.0) { // all values (almost) equal: avoid dividing by ~0
            val middle = (maxWeight + minWeight) / 2
            minWeight = middle - 1
            maxWeight = middle + 1
        }
        val padding = (maxWeight - minWeight) * 0.15
        minWeight -= padding
        maxWeight += padding

        // Grid lines with value labels on the left
        textPaint.textAlign = Paint.Align.RIGHT
        for (i in 0..2) {
            val y = top + chartHeight * i / 2f
            canvas.drawLine(left, y, right, y, gridPaint)
            val value = maxWeight - (maxWeight - minWeight) * i / 2.0
            canvas.drawText(Formatters.kg(Math.round(value * 10) / 10.0), left - 8f * density, y + 4f * density, textPaint)
        }

        // Point coordinates
        val xs = FloatArray(count) { if (count == 1) left + chartWidth / 2f else left + chartWidth * it / (count - 1) }
        val ys = FloatArray(count) { bottom - ((weights[it] - minWeight) / (maxWeight - minWeight)).toFloat() * chartHeight }

        if (count > 1) {
            // Smooth curve through the points
            val line = Path().apply {
                moveTo(xs[0], ys[0])
                for (i in 1 until count) {
                    val controlX = (xs[i - 1] + xs[i]) / 2f
                    cubicTo(controlX, ys[i - 1], controlX, ys[i], xs[i], ys[i])
                }
            }
            // Gradient area under the line
            val area = Path(line).apply {
                lineTo(xs[count - 1], bottom)
                lineTo(xs[0], bottom)
                close()
            }
            fillPaint.shader = LinearGradient(
                0f, top, 0f, bottom,
                ColorUtils.setAlphaComponent(accent, 110), Color.TRANSPARENT, Shader.TileMode.CLAMP
            )
            canvas.drawPath(area, fillPaint)
            canvas.drawPath(line, linePaint)
        }

        // Dots
        for (i in 0 until count) {
            canvas.drawCircle(xs[i], ys[i], 5f * density, dotPaint)
            canvas.drawCircle(xs[i], ys[i], 2.5f * density, dotCenterPaint)
        }

        // Date labels under the chart: first and last entry
        val labelY = height - 8f * density
        if (count == 1) {
            textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(DateUtils.formatUtcShortDate(points[0].first), xs[0], labelY, textPaint)
        } else {
            textPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(DateUtils.formatUtcShortDate(points.first().first), left, labelY, textPaint)
            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(DateUtils.formatUtcShortDate(points.last().first), right, labelY, textPaint)
        }
    }
}
