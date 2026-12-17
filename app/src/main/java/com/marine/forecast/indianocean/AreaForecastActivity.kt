
package com.marine.forecast.indianocean

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AreaForecastActivity : AppCompatActivity() {

    private val navy = Color.rgb(4, 23, 42)
    private val cyan = Color.rgb(0, 210, 225)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showAreaScreen()
    }

    private fun showAreaScreen() {
        val scroll = ScrollView(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 25, 20, 30)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(navy, Color.rgb(7, 66, 91), navy)
            )
        }

        scroll.addView(root)

        addText(root, "🌊  AREA FORECAST", 25f, white, true)
        addSpace(root, 10)

        addText(
            root,
            "INDIAN OCEAN MARINE WEATHER",
            13f, cyan, true
        )

        addSpace(root, 25)

        addText(root, "Select Your Forecast Area", 21f, white, true)
        addSpace(root, 8)

        addText(
            root,
            "Enter the four corner coordinates of your selected area.",
            14f, Color.LTGRAY, false
        )

        addSpace(root, 22)

        addCoordinateCard(root, "NORTH-WEST (NW)")
        addSpace(root, 15)

        addCoordinateCard(root, "NORTH-EAST (NE)")
        addSpace(root, 15)

        addCoordinateCard(root, "SOUTH-EAST (SE)")
        addSpace(root, 15)

        addCoordinateCard(root, "SOUTH-WEST (SW)")
        addSpace(root, 25)

        val button = TextView(this).apply {
            text = "GENERATE AREA FORECAST  →"
            textSize = 17f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(navy)
            setPadding(15, 20, 15, 20)
            background = GradientDrawable().apply {
                setColor(cyan)
                cornerRadius = 18f
            }
        }

        root.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        addSpace(root, 20)

        addText(
            root,
            "FORECAST PERIOD: 5 DAYS • HOURLY",
            13f, cyan, true
        )

        addSpace(root, 10)

        addText(
            root,
            "Wind • Waves • Swell • Rain • Clouds • Sea State",
            13f, Color.LTGRAY, false
        )

        setContentView(scroll)
    }

    private fun addCoordinateCard(
        parent: LinearLayout,
        heading: String
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(17, 17, 17, 17)
            background = GradientDrawable().apply {
                setColor(Color.rgb(10, 57, 79))
                cornerRadius = 18f
                setStroke(1, cyan)
            }
            elevation = 5f
        }

        val title = TextView(this).apply {
            text = heading
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cyan)
        }

        card.addView(title)
        addSpace(card, 12)

        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val latitude = createInput("Latitude")
        val longitude = createInput("Longitude")

        fields.addView(
            latitude,
            LinearLayout.LayoutParams(0, 55, 1f).apply {
                marginEnd = 8
            }
        )

        fields.addView(
            longitude,
            LinearLayout.LayoutParams(0, 55, 1f).apply {
                marginStart = 8
            }
        )

        card.addView(fields)

        parent.addView(
            card,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
    }

    private fun createInput(hintText: String): EditText {
        return EditText(this).apply {
            hint = hintText
            textSize = 14f
            setTextColor(white)
            setHintTextColor(Color.LTGRAY)
            setSingleLine(true)
            inputType = 8194
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.rgb(5, 38, 57))
                cornerRadius = 10f
                setStroke(1, Color.rgb(75, 145, 165))
            }
        }
    }

    private fun addText(
        parent: LinearLayout,
        value: String,
        size: Float,
        color: Int,
        bold: Boolean
    ) {
        val view = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
        parent.addView(view)
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, height)
        )
    }
}
