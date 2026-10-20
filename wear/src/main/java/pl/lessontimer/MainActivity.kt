package pl.lessontimer

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.Wearable
import java.time.Duration
import java.time.LocalDateTime

class MainActivity : Activity() {
    private lateinit var mins: TextView
    private lateinit var label: TextView
    private lateinit var next: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            refresh()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        fun tv(size: Float) = TextView(this).apply {
            textSize = size
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        }
        mins = tv(56f)
        label = tv(16f)
        next = tv(18f)
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(40, 20, 40, 20)
            addView(mins)
            addView(label)
            addView(next)
        })
        // pobierz ostatnio wysłany plan (gdyby zegarek go jeszcze nie miał)
        Wearable.getDataClient(this).dataItems.addOnSuccessListener { buf ->
            for (item in buf) {
                if (item.uri.path == "/schedule") {
                    DataMapItem.fromDataItem(item).dataMap.getString("json")?.let { Store.save(this, it) }
                }
            }
            buf.release()
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(tick)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(tick)
    }

    private fun refresh() {
        val lessons = Schedule.parse(getSharedPreferences("p", MODE_PRIVATE).getString("json", null))
        val now = LocalDateTime.now()
        val s = Schedule.current(lessons, now)
        if (s == null) {
            mins.text = "--"
            label.text = "Brak lekcji"
            next.text = ""
            return
        }
        val sec = Duration.between(now, s.to).seconds
        mins.text = ((sec + 59) / 60).toString()
        label.text = "min " + s.label
        next.text = s.next?.let { "Następna: $it" } ?: "To ostatnia lekcja"
    }
}
