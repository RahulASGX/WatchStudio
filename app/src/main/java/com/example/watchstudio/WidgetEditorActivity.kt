package com.example.watchstudio

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class WidgetEditorActivity : Activity() {
    private val elements = mutableListOf<WidgetElement>()
    private val undoStack = mutableListOf<String>()
    private val redoStack = mutableListOf<String>()
    private lateinit var canvas: EditorCanvasView
    private lateinit var layers: LinearLayout
    private lateinit var propertyFields: List<EditText>
    private lateinit var textField: EditText
    private lateinit var colorField: EditText
    private var selectedId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadDraft()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(13, 16, 27))
            setPadding(16, 12, 16, 12)
        }
        root.addView(buildToolbar())
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        canvas = EditorCanvasView(this).apply {
            elements = this@WidgetEditorActivity.elements.toList()
            onSelectionChanged = { id ->
                selectedId = id
                refreshLayers()
                populateProperties()
            }
            onBeforeElementChange = { rememberUndo() }
            onElementChanged = { changed ->
                val index = this@WidgetEditorActivity.elements.indexOfFirst { it.id == changed.id }
                if (index >= 0) this@WidgetEditorActivity.elements[index] = changed
                populateProperties()
            }
        }
        content.addView(canvas, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(255)
        ).apply { topMargin = dp(10); bottomMargin = dp(8) })
        content.addView(sectionTitle("ELEMENTS"))
        content.addView(horizontalButtons(
            "Text" to { addElement("text") },
            "Clock" to { addElement("clock") },
            "Date" to { addElement("date") },
            "Shape" to { addElement("shape") }
        ))
        content.addView(sectionTitle("LAYERS"))
        layers = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val layerScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        layerScroll.addView(layers)
        content.addView(layerScroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)))
        content.addView(horizontalButtons(
            "Up" to { moveLayer(1) },
            "Down" to { moveLayer(-1) },
            "Hide" to { toggleVisibility() },
            "Duplicate" to { duplicateSelected() },
            "Delete" to { deleteSelected() }
        ))
        content.addView(sectionTitle("POSITION & STYLE"))
        propertyFields = listOf(
            propertyField("X"), propertyField("Y"), propertyField("W"),
            propertyField("H"), propertyField("Rot")
        )
        val propertyRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        propertyFields.forEach { field ->
            propertyRow.addView(field, LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                marginEnd = dp(4)
            })
        }
        content.addView(propertyRow)
        textField = EditText(this).apply {
            hint = "Layer text"
            setTextColor(Color.WHITE)
            setHintTextColor(0xff858da0.toInt())
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT
            setBackgroundColor(0xff242b3a.toInt())
        }
        content.addView(textField, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)))
        val colorRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        colorField = EditText(this).apply {
            hint = "Foreground #RRGGBB"
            setTextColor(Color.WHITE)
            setHintTextColor(0xff858da0.toInt())
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT
        }
        colorRow.addView(colorField, LinearLayout.LayoutParams(0, dp(44), 1f))
        colorRow.addView(actionButton("Apply") { applyProperties() })
        content.addView(colorRow)
        content.addView(horizontalButtons(
            "Left" to { alignSelected("left") },
            "Center X" to { alignSelected("centerX") },
            "Right" to { alignSelected("right") },
            "Top" to { alignSelected("top") },
            "Center Y" to { alignSelected("centerY") },
            "Bottom" to { alignSelected("bottom") }
        ))
        content.addView(horizontalButtons(
            "Zoom −" to { canvas.setZoom(currentZoom() - 0.1f) },
            "Zoom +" to { canvas.setZoom(currentZoom() + 0.1f) }
        ))
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
        applyEdgeToEdge(root)
        refreshLayers()
        populateProperties()
    }

    private fun buildToolbar(): View {
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        toolbar.addView(TextView(this).apply {
            text = "WIDGET EDITOR"
            textSize = 15f
            letterSpacing = .08f
            setTextColor(0xff82d8ff.toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }, LinearLayout.LayoutParams(0, dp(46), 1f))
        toolbar.addView(actionButton("Save") { saveDraft() })
        toolbar.addView(actionButton("Undo") { undo() })
        toolbar.addView(actionButton("Redo") { redo() })
        toolbar.addView(actionButton("Preview") { showPreview() })
        return toolbar
    }

    private fun addElement(type: String) {
        rememberUndo()
        val element = when (type) {
            "clock" -> WidgetElement(type = type, x = 90f, y = 68f, width = 180f, height = 52f, text = "10:48", fontSize = 36f)
            "date" -> WidgetElement(type = type, x = 55f, y = 120f, width = 250f, height = 28f, text = "MONDAY  •  20 JULY", fontSize = 12f, foreground = 0xffaeb8cf.toInt())
            "shape" -> WidgetElement(type = type, x = 110f, y = 70f, width = 140f, height = 80f, text = "Shape", foreground = 0xff355070.toInt(), cornerRadius = 12f)
            else -> WidgetElement(type = type, x = 75f, y = 80f, width = 210f, height = 42f, text = "Your text", fontSize = 22f)
        }
        elements.add(element)
        select(element.id)
        syncCanvas()
    }

    private fun select(id: String?) {
        selectedId = id
        canvas.selectedId = id
        refreshLayers()
        populateProperties()
    }

    private fun selectedIndex() = elements.indexOfFirst { it.id == selectedId }

    private fun moveLayer(direction: Int) {
        val index = selectedIndex()
        val target = index + direction
        if (index < 0 || target !in elements.indices) return
        rememberUndo()
        val element = elements.removeAt(index)
        elements.add(target, element)
        syncCanvas()
    }

    private fun toggleVisibility() {
        val index = selectedIndex()
        if (index < 0) return
        rememberUndo()
        elements[index] = elements[index].copy(visible = !elements[index].visible)
        syncCanvas()
    }

    private fun duplicateSelected() {
        val index = selectedIndex()
        if (index < 0) return
        rememberUndo()
        val source = elements[index]
        val duplicate = source.copy(id = java.util.UUID.randomUUID().toString(),
            x = (source.x + 14f).coerceAtMost(EditorCanvasView.DESIGN_WIDTH - source.width),
            y = (source.y + 14f).coerceAtMost(EditorCanvasView.DESIGN_HEIGHT - source.height))
        elements.add(index + 1, duplicate)
        select(duplicate.id)
        syncCanvas()
    }

    private fun deleteSelected() {
        val index = selectedIndex()
        if (index < 0) return
        rememberUndo()
        elements.removeAt(index)
        select(elements.getOrNull((index - 1).coerceAtLeast(0))?.id)
        syncCanvas()
    }

    private fun applyProperties() {
        val index = selectedIndex()
        if (index < 0) return
        try {
            val values = propertyFields.map { it.text.toString().toFloatOrNull() ?: Float.NaN }
            val foreground = parseColor(colorField.text.toString(), elements[index].foreground)
            require(values.all { it.isFinite() } && values[2] > 0f && values[3] > 0f) {
                "Enter finite values and positive width and height."
            }
            rememberUndo()
            val x = values[0].coerceIn(0f, EditorCanvasView.DESIGN_WIDTH - 24f)
            val y = values[1].coerceIn(0f, EditorCanvasView.DESIGN_HEIGHT - 20f)
            val updated = elements[index].copy(
                x = x,
                y = y,
                width = values[2].coerceIn(24f, EditorCanvasView.DESIGN_WIDTH - x),
                height = values[3].coerceIn(20f, EditorCanvasView.DESIGN_HEIGHT - y),
                rotation = values[4],
                text = textField.text.toString(),
                foreground = foreground
            )
            elements[index] = updated
            syncCanvas()
            populateProperties()
        } catch (_: NumberFormatException) {
            Toast.makeText(this, "Enter valid numeric position, size, and rotation values.", Toast.LENGTH_SHORT).show()
        } catch (error: IllegalArgumentException) {
            Toast.makeText(this, error.message ?: "Invalid property value.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun alignSelected(alignment: String) {
        val index = selectedIndex()
        if (index < 0) return
        rememberUndo()
        val element = elements[index]
        elements[index] = element.copy(
            x = when (alignment) {
                "left" -> 0f
                "centerX" -> (EditorCanvasView.DESIGN_WIDTH - element.width) / 2f
                "right" -> EditorCanvasView.DESIGN_WIDTH - element.width
                else -> element.x
            },
            y = when (alignment) {
                "top" -> 0f
                "centerY" -> (EditorCanvasView.DESIGN_HEIGHT - element.height) / 2f
                "bottom" -> EditorCanvasView.DESIGN_HEIGHT - element.height
                else -> element.y
            }
        )
        syncCanvas()
    }

    private fun rememberUndo() {
        undoStack.add(WidgetDesignStore.encode(WidgetDesign(elements.toList())))
        if (undoStack.size > 50) undoStack.removeAt(0)
        redoStack.clear()
    }

    private fun undo() {
        if (undoStack.isEmpty()) return
        redoStack.add(WidgetDesignStore.encode(WidgetDesign(elements.toList())))
        restore(undoStack.removeAt(undoStack.lastIndex))
    }

    private fun redo() {
        if (redoStack.isEmpty()) return
        undoStack.add(WidgetDesignStore.encode(WidgetDesign(elements.toList())))
        restore(redoStack.removeAt(redoStack.lastIndex))
    }

    private fun restore(encoded: String) {
        elements.clear()
        elements.addAll(WidgetDesignStore.decode(encoded).elements)
        select(elements.lastOrNull()?.id)
        syncCanvas()
    }

    private fun syncCanvas() {
        canvas.elements = elements.toList()
        canvas.selectedId = selectedId
        refreshLayers()
        populateProperties()
    }

    private fun refreshLayers() {
        if (!::layers.isInitialized) return
        layers.removeAllViews()
        elements.forEach { element ->
            val button = actionButton(
                "${if (element.id == selectedId) "● " else ""}${if (element.visible) "" else "◌ "}${element.type.uppercase()}"
            ) { select(element.id) }
            layers.addView(button)
        }
        canvas.selectedId = selectedId
    }

    private fun populateProperties() {
        if (!::propertyFields.isInitialized || !::textField.isInitialized || !::colorField.isInitialized) return
        val element = elements.firstOrNull { it.id == selectedId } ?: return
        listOf(element.x, element.y, element.width, element.height, element.rotation).forEachIndexed { index, value ->
            propertyFields[index].setText(if (value % 1f == 0f) value.toInt().toString() else value.toString())
        }
        textField.setText(element.text)
        colorField.setText(String.format("#%06X", 0xFFFFFF and element.foreground))
    }

    private fun saveDraft() {
        try {
            WidgetDesignStore.save(this, WidgetDesign(elements.toList()))
            Toast.makeText(this, "Draft saved on this device.", Toast.LENGTH_SHORT).show()
        } catch (error: RuntimeException) {
            Toast.makeText(this, "Could not save draft: ${error.message ?: "storage error"}", Toast.LENGTH_LONG).show()
        }
    }

    private fun loadDraft() {
        val saved = WidgetDesignStore.load(this)
        if (saved == null) {
            elements.addAll(WidgetDesignStore.emptyDesign().elements)
            return
        }
        try {
            elements.addAll(WidgetDesignStore.decode(saved).elements)
        } catch (error: org.json.JSONException) {
            elements.addAll(WidgetDesignStore.emptyDesign().elements)
            Toast.makeText(this, "Saved draft was unreadable; a new design was opened.", Toast.LENGTH_LONG).show()
        } catch (error: IllegalArgumentException) {
            elements.addAll(WidgetDesignStore.emptyDesign().elements)
            Toast.makeText(this, "Saved draft was invalid; a new design was opened.", Toast.LENGTH_LONG).show()
        }
    }

    private fun showPreview() {
        val preview = EditorCanvasView(this).apply {
            elements = this@WidgetEditorActivity.elements.toList()
            selectedId = null
            previewMode = true
        }
        val wrapper = LinearLayout(this).apply {
            setPadding(dp(16), dp(16), dp(16), dp(16))
            addView(preview, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(230)))
        }
        AlertDialog.Builder(this)
            .setTitle("Widget preview")
            .setView(wrapper)
            .setPositiveButton("Done", null)
            .show()
    }

    private fun currentZoom() = canvas.getZoom()

    private fun propertyField(label: String) = EditText(this).apply {
        hint = label
        setTextColor(Color.WHITE)
        setHintTextColor(0xff858da0.toInt())
        setSingleLine(true)
        inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED or InputType.TYPE_NUMBER_FLAG_DECIMAL
        textSize = 13f
        setPadding(dp(7), 0, dp(4), 0)
        setBackgroundColor(0xff242b3a.toInt())
    }

    private fun sectionTitle(title: String) = TextView(this).apply {
        text = title
        textSize = 11f
        letterSpacing = .1f
        setTextColor(0xff82d8ff.toInt())
        setPadding(0, dp(9), 0, dp(4))
    }

    private fun horizontalButtons(vararg actions: Pair<String, () -> Unit>): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val scroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        actions.forEach { (label, action) -> row.addView(actionButton(label, action)) }
        scroll.addView(row)
        return scroll
    }

    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 11f
        isAllCaps = false
        setTextColor(Color.WHITE)
        backgroundTintList = android.content.res.ColorStateList.valueOf(0xff293448.toInt())
        setPadding(dp(7), 0, dp(7), 0)
        minHeight = dp(40)
        minWidth = dp(48)
        setOnClickListener { action() }
    }

    private fun parseColor(value: String, fallback: Int): Int {
        if (value.isBlank()) return fallback
        return try {
            Color.parseColor(if (value.startsWith("#")) value else "#$value")
        } catch (_: IllegalArgumentException) {
            throw IllegalArgumentException("Use a valid color such as #AABBCC.")
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
