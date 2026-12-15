
package com.internetvault.app

import android.app.Activity
import android.os.Bundle
import android.net.TrafficStats
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {

    private var limit = 50
    private var english = false
    private var startBytes = 0L
    private var used = 0.0

    private lateinit var usage: TextView
    private lateinit var info: TextView
    private lateinit var progress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        startBytes = (
            TrafficStats.getTotalRxBytes() +
            TrafficStats.getTotalTxBytes()
        )

        createScreen()
    }

    private fun createScreen() {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(25, 35, 25, 25)
            setBackgroundColor(Color.rgb(6, 17, 31))
        }

        val title = TextView(this).apply {
            text = "◈ Internet Vault"
            textSize = 27f
            setTextColor(Color.rgb(50, 160, 255))
            gravity = Gravity.CENTER
        }

        layout.addView(title)

        usage = TextView(this).apply {
            textSize = 35f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            text = "0.00 GB"
            setPadding(10, 25, 10, 10)
        }

        layout.addView(usage)

        info = TextView(this).apply {
            textSize = 17f
            setTextColor(Color.WHITE)
        }

        layout.addView(info)

        progress = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
        }

        layout.addView(
            progress,
            LinearLayout.LayoutParams(-1, 15)
        )

        val planTitle = TextView(this).apply {
            text = if (english) "Choose package" else "اختر الباقة"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(10, 25, 10, 10)
        }

        layout.addView(planTitle)

        val plans = listOf(
            "1 GB", "5 GB", "10 GB",
            "15 GB", "20 GB", "30 GB", "50 GB"
        )

        val values = listOf(1, 5, 10, 15, 20, 30, 50)

        val spinner = Spinner(this)

        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            plans
        )

        spinner.setSelection(6)

        spinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    limit = values[position]
                    updateScreen()
                }
            }

        layout.addView(spinner)

        val updateButton = Button(this).apply {
            text = if (english) "Refresh usage" else "تحديث الاستهلاك"

            setOnClickListener {
                updateScreen()
            }
        }

        layout.addView(updateButton)

        val languageButton = Button(this).apply {
            text = "العربية / English"

            setOnClickListener {
                english = !english
                createScreen()
            }
        }

        layout.addView(languageButton)

        val note = TextView(this).apply {
            text = if (english)
                "This app monitors approximate device traffic. It does not store internet."
            else
                "هذا التطبيق يراقب استهلاك بيانات الجهاز تقريبياً ولا يخزن الإنترنت."

            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(10, 25, 10, 10)
        }

        layout.addView(note)

        setContentView(layout)
        updateScreen()
    }

    private fun updateScreen() {

        val currentBytes =
            TrafficStats.getTotalRxBytes() +
            TrafficStats.getTotalTxBytes()

        val bytes = if (
            currentBytes >= 0 && startBytes >= 0
        ) {
            (currentBytes - startBytes).coerceAtLeast(0)
        } else {
            0L
        }

        used = bytes.toDouble() /
            (1024.0 * 1024.0 * 1024.0)

        usage.text = String.format(
            Locale.US,
            "%.2f GB",
            used
        )

        info.text = if (english) {
            "Limit: $limit GB"
        } else {
            "الحد الأقصى: $limit GB"
        }

        progress.progress =
            ((used / limit) * 100).toInt()
                .coerceIn(0, 100)
    }
}
