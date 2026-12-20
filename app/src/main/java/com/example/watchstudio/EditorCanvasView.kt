package com.example.watchstudio

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.text.TextPaint
import android.view.MotionEvent
import android.view.View
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

class EditorCanvasView(context: Context) : View(context) {
    var elements: List<WidgetElement> = emptyList()
        set(value) {
            field = value
            invalidate()
        }
    var selectedId: String? = null
        set(value) {
            field = value
            invalidate()
        }
    var previewMode = false
    var onSelectionChanged: ((String?) -> Unit)? = null
    var onBeforeElementChange: (() -> Unit)? = null
    var onElementChanged: ((WidgetElement) -> Unit)? = null

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
        color = 0xff6ed6ff.toInt()
    }
    private val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xff6ed6ff.toInt()
    }
    private var zoom = 1f
    private var scale = 1f
    private var offsetX = 0f
    private var offsetY = 0f
    private var panX = 0f
    private var panY = 0f
    private var activeId: String? = null
    private var resizing = false
    private var panning = false
    private var lastX = 0f
    private var lastY = 0f
    private var lastTouchX = 0f
    private var lastTouchY = 0f

    init {
        setBackgroundColor(0xff111522.toInt())
    }

    fun setZoom(value: Float) {
        zoom = value.coerceIn(0.65f, 1.5f)
        clampPan()
        invalidate()
    }

    fun getZoom() = zoom

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        scale = min(width / DESIGN_WIDTH, height / DESIGN_HEIGHT) * zoom
        clampPan()
        offsetX = (width - DESIGN_WIDTH * scale) / 2f + panX
        offsetY = (height - DESIGN_HEIGHT * scale) / 2f + panY
        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)
        fillPaint.color = 0xff1d2332.toInt()
        fillPaint.style = Paint.Style.FILL
        canvas.drawRoundRect(0f, 0f, DESIGN_WIDTH, DESIGN_HEIGHT, 16f, 16f, fillPaint)
        elements.forEach { element ->
            if (element.visible) drawElement(canvas, element)
        }
        selectedId?.let { id ->
            if (!previewMode) elements.firstOrNull { it.id == id && it.visible }?.let { element ->
                canvas.save()
                canvas.rotate(element.rotation, element.x + element.width / 2f, element.y + element.height / 2f)
                canvas.drawRoundRect(
                    element.x - 3f, element.y - 3f,
                    element.x + element.width + 3f, element.y + element.height + 3f,
                    4f, 4f, outlinePaint
                )
                canvas.drawCircle(element.x + element.width, element.y + element.height, 5f, handlePaint)
                canvas.restore()
            }
        }
        canvas.restore()
        if (!previewMode && elements.any { it.visible && it.type == "clock" }) {
            postInvalidateDelayed(60_000L - System.currentTimeMillis() % 60_000L)
        }
    }

    private fun drawElement(canvas: Canvas, element: WidgetElement) {
        canvas.save()
        canvas.rotate(element.rotation, element.x + element.width / 2f, element.y + element.height / 2f)
        val rect = RectF(element.x, element.y, element.x + element.width, element.y + element.height)
        if (element.background != android.graphics.Color.TRANSPARENT) {
            fillPaint.color = element.background
            fillPaint.style = Paint.Style.FILL
            canvas.drawRoundRect(rect, element.cornerRadius, element.cornerRadius, fillPaint)
        }
        if (element.type == "shape") {
            fillPaint.color = element.foreground
            fillPaint.style = Paint.Style.FILL
            canvas.drawRoundRect(rect, element.cornerRadius, element.cornerRadius, fillPaint)
        } else {
            textPaint.color = element.foreground
            textPaint.textSize = element.fontSize
            textPaint.typeface = android.graphics.Typeface.create(
                "sans-serif",
                if (element.type == "clock") android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
            )
            textPaint.textAlign = Paint.Align.CENTER
            val label = when (element.type) {
                "clock" -> SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                else -> element.text
            }
            val baseline = rect.centerY() - (textPaint.ascent() + textPaint.descent()) / 2f
            canvas.drawText(label, rect.centerX(), baseline, textPaint)
        }
        canvas.restore()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (previewMode) return false
        val x = ((event.x - offsetX) / scale).coerceIn(0f, DESIGN_WIDTH)
        val y = ((event.y - offsetY) / scale).coerceIn(0f, DESIGN_HEIGHT)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                val hit = elements.asReversed().firstOrNull {
                    it.visible && x >= it.x && x <= it.x + it.width && y >= it.y && y <= it.y + it.height
                }
                activeId = hit?.id
                panning = hit == null && zoom > 1f
                onSelectionChanged?.invoke(activeId)
                resizing = hit != null && x >= hit.x + hit.width - 18f && y >= hit.y + hit.height - 18f
                if (hit != null) {
                    onBeforeElementChange?.invoke()
                    lastX = x
                    lastY = y
                }
                lastTouchX = event.x
                lastTouchY = event.y
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (panning) {
                    panX += event.x - lastTouchX
                    panY += event.y - lastTouchY
                    lastTouchX = event.x
                    lastTouchY = event.y
                    clampPan()
                    invalidate()
                    return true
                }
                val id = activeId ?: return true
                val index = elements.indexOfFirst { it.id == id }
                if (index >= 0) {
                    val element = elements[index]
                    val dx = x - lastX
                    val dy = y - lastY
                    val moved = if (resizing) {
                        element.copy(
                            width = (element.width + dx).coerceIn(24f, DESIGN_WIDTH - element.x),
                            height = (element.height + dy).coerceIn(20f, DESIGN_HEIGHT - element.y)
                        )
                    } else {
                        element.copy(
                            x = (element.x + dx).coerceIn(0f, DESIGN_WIDTH - element.width),
                            y = (element.y + dy).coerceIn(0f, DESIGN_HEIGHT - element.height)
                        )
                    }
                    elements = elements.toMutableList().also { it[index] = moved }
                    onElementChanged?.invoke(moved)
                }
                lastX = x
                lastY = y
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                activeId = null
                panning = false
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun clampPan() {
        val maxX = ((DESIGN_WIDTH * scale - width) / 2f).coerceAtLeast(0f)
        val maxY = ((DESIGN_HEIGHT * scale - height) / 2f).coerceAtLeast(0f)
        panX = panX.coerceIn(-maxX, maxX)
        panY = panY.coerceIn(-maxY, maxY)
    }

    companion object {
        const val DESIGN_WIDTH = 360f
        const val DESIGN_HEIGHT = 220f
    }
}
