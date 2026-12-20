package com.example.watchstudio

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(26, 42, 26, 26)
            setBackgroundColor(Color.rgb(13, 16, 27))
        }
        root.addView(TextView(this).apply {
            text = "WATCH STUDIO"
            textSize = 13f
            letterSpacing = .22f
            setTextColor(Color.rgb(130, 216, 255))
        })
        root.addView(TextView(this).apply {
            text = "Your clock.\nYour style."
            textSize = 34f
            setTextColor(Color.WHITE)
            setPadding(0, 18, 0, 12)
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        })
        root.addView(TextView(this).apply {
            text = "Create a personalised clock for your Android home screen. Choose a look, add the widget, and keep time your way."
            textSize = 16f
            setTextColor(Color.rgb(190, 198, 216))
            setPadding(0, 0, 0, 26)
        })
        val preview = TextView(this).apply {
            text = "10:48\nSATURDAY  •  19 DECEMBER"
            gravity = Gravity.CENTER
            textSize = 29f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(31, 37, 57))
            setPadding(18, 30, 18, 30)
        }
        root.addView(preview, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(TextView(this).apply {
            text = "HOW TO ADD YOUR WIDGET"
            textSize = 12f
            letterSpacing = .12f
            setTextColor(Color.rgb(130, 216, 255))
            setPadding(0, 30, 0, 10)
        })
        root.addView(TextView(this).apply {
            text = "1. Go to your phone's home screen.\n2. Touch and hold an empty area.\n3. Tap Widgets, then find Watch Studio.\n4. Drag the clock onto your home screen.\n5. Pick a style in the setup screen."
            textSize = 15f
            setTextColor(Color.rgb(220, 225, 238))
            setLineSpacing(7f, 1f)
        })
        root.addView(Button(this).apply {
            text = "CREATE A WIDGET"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, WidgetEditorActivity::class.java))
            }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = 24
        })
        root.addView(Button(this).apply {
            text = "OPEN WIDGET PICKER"
            setOnClickListener {
                Toast.makeText(this@MainActivity, "Long-press your home screen, choose Widgets, then select Watch Studio.", Toast.LENGTH_LONG).show()
            }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 10 })
        setContentView(root)
        applyEdgeToEdge(root)
    }
}
