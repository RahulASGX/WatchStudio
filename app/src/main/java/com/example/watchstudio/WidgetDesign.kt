package com.example.watchstudio

import android.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class WidgetElement(
    val id: String = UUID.randomUUID().toString(),
    val type: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val rotation: Float = 0f,
    val text: String,
    val foreground: Int = Color.WHITE,
    val background: Int = Color.TRANSPARENT,
    val visible: Boolean = true,
    val fontSize: Float = 20f,
    val cornerRadius: Float = 8f
)

data class WidgetDesign(val elements: List<WidgetElement>)

object WidgetDesignStore {
    private const val PREFERENCES_NAME = "widget_editor"
    private const val DRAFT_KEY = "draft"

    fun save(context: android.content.Context, design: WidgetDesign) {
        context.getSharedPreferences(PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
            .edit()
            .putString(DRAFT_KEY, encode(design))
            .apply()
    }

    fun load(context: android.content.Context): String? =
        context.getSharedPreferences(PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
            .getString(DRAFT_KEY, null)

    fun encode(design: WidgetDesign): String {
        val elements = JSONArray()
        design.elements.forEach { element ->
            elements.put(JSONObject().apply {
                put("id", element.id)
                put("type", element.type)
                put("x", element.x.toDouble())
                put("y", element.y.toDouble())
                put("width", element.width.toDouble())
                put("height", element.height.toDouble())
                put("rotation", element.rotation.toDouble())
                put("text", element.text)
                put("foreground", element.foreground)
                put("background", element.background)
                put("visible", element.visible)
                put("fontSize", element.fontSize.toDouble())
                put("cornerRadius", element.cornerRadius.toDouble())
            })
        }
        return JSONObject().put("version", 1).put("elements", elements).toString()
    }

    fun decode(encoded: String): WidgetDesign {
        val root = JSONObject(encoded)
        require(root.getInt("version") == 1) { "Unsupported design version" }
        val elements = root.getJSONArray("elements")
        val decoded = buildList {
            for (index in 0 until elements.length()) {
                val item = elements.getJSONObject(index)
                val element = WidgetElement(
                    id = item.getString("id"),
                    type = item.getString("type"),
                    x = item.getDouble("x").toFloat(),
                    y = item.getDouble("y").toFloat(),
                    width = item.getDouble("width").toFloat(),
                    height = item.getDouble("height").toFloat(),
                    rotation = item.optDouble("rotation", 0.0).toFloat(),
                    text = item.getString("text"),
                    foreground = item.optInt("foreground", Color.WHITE),
                    background = item.optInt("background", Color.TRANSPARENT),
                    visible = item.optBoolean("visible", true),
                    fontSize = item.optDouble("fontSize", 20.0).toFloat(),
                    cornerRadius = item.optDouble("cornerRadius", 8.0).toFloat()
                )
                require(element.type in setOf("text", "clock", "date", "shape")) { "Invalid element type" }
                require(element.x.isFinite() && element.y.isFinite() &&
                    element.width.isFinite() && element.height.isFinite() &&
                    element.rotation.isFinite() && element.fontSize.isFinite() &&
                    element.cornerRadius.isFinite() && element.width > 0f && element.height > 0f &&
                    element.x >= 0f && element.y >= 0f &&
                    element.x + element.width <= EditorCanvasView.DESIGN_WIDTH &&
                    element.y + element.height <= EditorCanvasView.DESIGN_HEIGHT &&
                    element.fontSize in 1f..200f && element.cornerRadius >= 0f) {
                    "Invalid element bounds or style"
                }
                add(element)
            }
        }
        return WidgetDesign(decoded)
    }

    fun emptyDesign() = WidgetDesign(
        listOf(
            WidgetElement(
                type = "clock",
                x = 70f,
                y = 55f,
                width = 220f,
                height = 60f,
                text = "10:48",
                fontSize = 42f
            ),
            WidgetElement(
                type = "date",
                x = 57f,
                y = 126f,
                width = 246f,
                height = 28f,
                text = "SATURDAY  •  19 DECEMBER",
                foreground = Color.rgb(174, 184, 207),
                fontSize = 12f
            )
        )
    )
}
