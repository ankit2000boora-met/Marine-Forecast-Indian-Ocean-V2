
package com.marine.forecast.indianocean

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val navy = Color.rgb(4, 23, 42)
    private val cyan = Color.rgb(0, 210, 225)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {
        val scroll = ScrollView(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 25, 22, 30)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(navy, Color.rgb(7, 66, 91), navy)
            )
        }

        scroll.addView(root)

        // MARINE FORECAST LOGO
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.marine_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Marine Forecast Indian Ocean logo"
        }

        root.addView(
            logo,
            LinearLayout.LayoutParams(190, 190).apply {
                gravity = Gravity.CENTER
            }
        )

        addSpace(root, 10)

        val top = TextView(this).apply {
            text = "🌊  MARINE FORECAST"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(top)

        addSpace(root, 10)

        addText(
            root,
            "INDIAN OCEAN  •  MARINE WEATHER INTELLIGENCE",
            12f,
            cyan,
            true
        )

        addSpace(root, 25)

        val hero = TextView(this).apply {
            text = "NAVIGATE THE OCEAN WITH CONFIDENCE"
            textSize = 23f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            setPadding(10, 35, 10, 35)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(9, 92, 120),
                    Color.rgb(3, 40, 66)
                )
            ).apply {
                cornerRadius = 25f
            }
        }
        root.addView(hero)

        addSpace(root, 30)

        addText(root, "Choose Your Forecast", 24f, white, true)
        addSpace(root, 10)

        addText(
            root,
            "Professional marine conditions across the Indian Ocean",
            14f,
            Color.LTGRAY,
            false
        )

        addSpace(root, 28)

        addCard(
            root,
            "🗺️  AREA FORECAST",
            "Four corner coordinates",
            "Regional wind, waves, swell and weather conditions",
            "AREA"
        )

        addSpace(root, 22)

        addCard(
            root,
            "📍  SINGLE POINT FORECAST",
            "Latitude and longitude",
            "Compare GFS and ECMWF forecasts",
            "POINT"
        )

        addSpace(root, 35)

        addText(
            root,
            "WIND  •  WAVES  •  SWELL  •  SEA STATE",
            13f,
            cyan,
            true
        )

        addSpace(root, 12)

        addText(
            root,
            "5-DAY HOURLY MARINE FORECAST",
            12f,
            Color.LTGRAY,
            true
        )

        // CREATOR BRANDING - HOME SCREEN ONLY

        addSpace(root, 35)

        val divider = View(this).apply {
            setBackgroundColor(Color.rgb(65, 135, 155))
        }

        root.addView(
            divider,
            LinearLayout.LayoutParams(110, 2).apply {
                gravity = Gravity.CENTER
            }
        )

        addSpace(root, 18)

        val symbols = TextView(this).apply {
            text = "✦   ⚓   🧭   ✦"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(cyan)
        }
        root.addView(symbols)

        addSpace(root, 14)

        val designedBy = TextView(this).apply {
            text = "Designed & Forecasted by"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(185, 201, 216))
            typeface = Typeface.DEFAULT
        }
        root.addView(designedBy)

        addSpace(root, 5)

        val creatorName = TextView(this).apply {
            text = "Ankit Boora"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(227, 213, 184))
            typeface = Typeface.create("cursive", Typeface.NORMAL)
        }
        root.addView(creatorName)

        addSpace(root, 8)

        val profession = TextView(this).apply {
            text = "🌦️  MARINE WEATHER FORECASTER  🌊"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(profession)

        addSpace(root, 10)

        addText(
            root,
            "WIND  •  WAVES  •  SWELL  •  WEATHER",
            10f,
            Color.LTGRAY,
            false
        )

        setContentView(scroll)
    }

    private fun addCard(
        parent: LinearLayout,
        title: String,
        subtitle: String,
        detail: String,
        mode: String
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 25, 22, 25)
            background = GradientDrawable().apply {
                setColor(Color.rgb(10, 57, 79))
                cornerRadius = 25f
                setStroke(2, cyan)
            }
            elevation = 8f
            isClickable = true
            isFocusable = true

            setOnClickListener {
                if (mode == "AREA") {
                    startActivity(
                        android.content.Intent(
                            this@MainActivity,
                            AreaForecastActivity::class.java
                        )
                    )
                } else {
                    startActivity(
                        android.content.Intent(
                            this@MainActivity,
                            PointForecastActivity::class.java
                        )
                    )
                }
            }
        }

        val heading = TextView(this).apply {
            text = title
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
        }

        val sub = TextView(this).apply {
            text = subtitle
            textSize = 15f
            setTextColor(cyan)
        }

        val info = TextView(this).apply {
            text = detail
            textSize = 14f
            setTextColor(Color.LTGRAY)
        }

        card.addView(heading)
        addSpace(card, 13)
        card.addView(sub)
        addSpace(card, 13)
        card.addView(info)

        parent.addView(
            card,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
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
