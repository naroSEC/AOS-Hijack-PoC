package com.taskhijack.poc

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable

/** 검정·노랑 사선 경고무늬 테두리와 빨간 내부 배경을 그린다. */
class HazardBorderDrawable(context: Context) : Drawable() {

    private val density = context.resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderWidth = 14f * density
    private val stripeWidth = 24f * density
    private val cornerRadius = 8f * density

    override fun draw(canvas: Canvas) {
        val area = RectF(bounds)

        // 검정 바탕 위에 노란 사선을 반복해 경고 테이프 패턴을 만든다.
        paint.color = Color.BLACK
        canvas.drawRoundRect(area, cornerRadius, cornerRadius, paint)

        canvas.save()
        canvas.clipRect(area)
        paint.color = Color.rgb(255, 210, 0)
        var x = -area.height()
        while (x < area.width() + area.height()) {
            val stripe = floatArrayOf(
                x, area.bottom,
                x + stripeWidth, area.bottom,
                x + area.height() + stripeWidth, area.top,
                x + area.height(), area.top
            )
            val path = android.graphics.Path().apply {
                moveTo(stripe[0], stripe[1])
                lineTo(stripe[2], stripe[3])
                lineTo(stripe[4], stripe[5])
                lineTo(stripe[6], stripe[7])
                close()
            }
            canvas.drawPath(path, paint)
            x += stripeWidth * 2f
        }
        canvas.restore()

        // 패턴 위에 내부 패널을 덮어 일정한 두께의 테두리만 남긴다.
        val inner = RectF(area).apply { inset(borderWidth, borderWidth) }
        paint.color = Color.rgb(183, 28, 28)
        canvas.drawRoundRect(
            inner,
            (cornerRadius - 2f * density).coerceAtLeast(0f),
            (cornerRadius - 2f * density).coerceAtLeast(0f),
            paint
        )
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Android")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
