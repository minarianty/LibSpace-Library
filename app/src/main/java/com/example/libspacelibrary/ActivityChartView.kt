package com.example.libspacelibrary

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View

/** Grafik garis sederhana untuk kartu "Aktivitas Perpustakaan" pada Dashboard. */
class ActivityChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#243E76")
        strokeWidth = 7f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#40243E76")
        style = Paint.Style.FILL
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#243E76")
        style = Paint.Style.FILL
    }

    private val lastDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3D4415")
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0 || h <= 0) return

        // Nilai relatif sirkulasi 7 hari terakhir (naik konsisten seperti referensi).
        val values = floatArrayOf(0.80f, 0.68f, 0.70f, 0.46f, 0.50f, 0.25f, 0.12f)
        val step = w / (values.size - 1)

        val path = Path()
        path.moveTo(0f, h * values[0])
        for (i in 1 until values.size) {
            val px = step * (i - 1)
            val cx = step * i
            val mid = (px + cx) / 2f
            path.cubicTo(
                mid, h * values[i - 1],
                mid, h * values[i],
                cx, h * values[i]
            )
        }

        val fill = Path(path)
        fill.lineTo(w, h)
        fill.lineTo(0f, h)
        fill.close()

        canvas.drawPath(fill, fillPaint)
        canvas.drawPath(path, linePaint)

        values.forEachIndexed { index, value ->
            val x = step * index
            val y = h * value
            canvas.drawCircle(x, y, if (index == values.size - 1) 10f else 8f,
                if (index == values.size - 1) lastDotPaint else dotPaint)
        }

        // garis dasar halus
        val baseline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1A243E76")
            strokeWidth = 2f
        }
        canvas.drawLine(0f, h - 2f, w, h - 2f, baseline)
    }
}
