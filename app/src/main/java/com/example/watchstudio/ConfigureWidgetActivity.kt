package com.example.watchstudio

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class ConfigureWidgetActivity : Activity() {
    private var widgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    private var selected = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        widgetId = intent?.extras?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return }
        selected = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
            .getInt(widgetId.toString(), 0)
            .coerceIn(themes.indices)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 30, 24, 24)
            setBackgroundColor(Color.rgb(13, 16, 27))
        }
        val themeButtons = mutableListOf<Button>()
        root.addView(TextView(this).apply {
            text = "CUSTOMISE YOUR CLOCK"
            textSize = 21f
            setTextColor(Color.WHITE)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "Choose a style for this home-screen widget. You can add more widgets with different looks."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 10, 0, 22)
        })
        themes.forEachIndexed { index, theme ->
            val themeButton = Button(this).apply {
                text = "${theme.name}  ·  ${if (index == selected) "SELECTED" else "SELECT"}"
                setOnClickListener {
                    selected = index
                    themeButtons.forEachIndexed { buttonIndex, button ->
                        button.text = "${themes[buttonIndex].name}  ·  ${if (buttonIndex == selected) "SELECTED" else "SELECT"}"
                    }
                }
            }
            themeButtons.add(themeButton)
            root.addView(themeButton, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        root.addView(Button(this).apply {
            text = "ADD TO HOME SCREEN"
            setOnClickListener {
                getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
                    .edit()
                    .putInt(widgetId.toString(), selected)
                    .apply()
                ClockWidgetProvider.updateWidget(this@ConfigureWidgetActivity, AppWidgetManager.getInstance(this@ConfigureWidgetActivity), widgetId)
                val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                setResult(RESULT_OK, result)
                finish()
            }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 18 })
        setContentView(root)
        applyEdgeToEdge(root)
    }
    data class Theme(val name: String, val background: Int, val time: Int, val date: Int)
    companion object {
        private const val PREFERENCES_NAME = "widget_themes"

        private val themes = listOf(
            Theme("MIDNIGHT", Color.rgb(20, 24, 38), Color.WHITE, Color.rgb(167, 183, 218)),
            Theme("PAPER", Color.rgb(244, 239, 226), Color.rgb(35, 38, 43), Color.rgb(93, 96, 100)),
            Theme("NEON", Color.rgb(20, 25, 31), Color.rgb(104, 255, 190), Color.rgb(180, 206, 199)),
            Theme("OCEAN", Color.rgb(14, 54, 78), Color.rgb(235, 250, 255), Color.rgb(159, 211, 229))
        )

        fun getTheme(context: android.content.Context, id: Int): Theme {
            val index = context.getSharedPreferences(PREFERENCES_NAME, Activity.MODE_PRIVATE)
                .getInt(id.toString(), 0)
            return themes[index.coerceIn(themes.indices)]
        }
    }
}
