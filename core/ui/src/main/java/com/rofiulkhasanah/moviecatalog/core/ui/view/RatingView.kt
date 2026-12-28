package com.rofiulkhasanah.moviecatalog.core.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.content.withStyledAttributes
import com.rofiulkhasanah.moviecatalog.core.ui.R
import java.util.Locale

class RatingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {
    private val strokePx = resources.getDimension(R.dimen.rating_stroke)
    private val ringBounds = RectF()
    private val trackPaint = ringPaint(R.color.surface_variant)
    private val progressPaint = ringPaint(R.color.rating)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.on_surface)
        textSize = resources.getDimension(R.dimen.rating_text)
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private var label = ""

    var rating: Float = 0f
        set(value) {
            field = value.coerceIn(0f, MAX_RATING)
            label = String.format(Locale.getDefault(), "%.1f", field)
            contentDescription = resources.getString(R.string.rating_description, label)
            invalidate()
        }

    init {
        context.withStyledAttributes(attrs, R.styleable.RatingView, defStyleAttr) {
            rating = getFloat(R.styleable.RatingView_rating, 0f)
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desired = resources.getDimensionPixelSize(R.dimen.rating_size)
        val size = minOf(resolveSize(desired, widthMeasureSpec), resolveSize(desired, heightMeasureSpec))
        setMeasuredDimension(size, size)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val inset = strokePx / 2
        ringBounds.set(inset, inset, w - inset, h - inset)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawArc(ringBounds, START_ANGLE, FULL_CIRCLE, false, trackPaint)
        canvas.drawArc(ringBounds, START_ANGLE, FULL_CIRCLE * rating / MAX_RATING, false, progressPaint)
        val baseline = height / 2f - (textPaint.ascent() + textPaint.descent()) / 2f
        canvas.drawText(label, width / 2f, baseline, textPaint)
    }

    private fun ringPaint(@ColorRes colorRes: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, colorRes)
        style = Paint.Style.STROKE
        strokeWidth = strokePx
        strokeCap = Paint.Cap.ROUND
    }

    private companion object {
        const val MAX_RATING = 10f
        const val FULL_CIRCLE = 360f
        const val START_ANGLE = -90f
    }
}