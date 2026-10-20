package pl.lessontimer

import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable

class MainActivity : Activity() {
    private val days = listOf("Poniedziałek", "Wtorek", "Środa", "Czwartek", "Piątek", "Sobota", "Niedziela")
    private var lessons = mutableListOf<Lesson>()
    private var start = 8 * 60
    private var end = 8 * 60 + 45
    private lateinit var list: LinearLayout
    private lateinit var startBtn: Button
    private lateinit var endBtn: Button

    private fun dp(x: Int) = (x * resources.displayMetrics.density).toInt()
    private fun fmt(m: Int) = "%02d:%02d".format(m / 60, m % 60)

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        lessons = Schedule.parse(getSharedPreferences("p", MODE_PRIVATE).getString("json", null)).toMutableList()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(24), dp(16), dp(16))
        }
        val daySpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, days)
        }
        val name = EditText(this).apply {
            hint = "Nazwa lekcji"
            setSingleLine()
        }
        startBtn = Button(this)
        endBtn = Button(this)
        startBtn.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                start = h * 60 + m
                if (end <= start) end = start + 45
                refreshButtons()
            }, start / 60, start % 60, true).show()
        }
        endBtn.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                end = h * 60 + m
                refreshButtons()
            }, end / 60, end % 60, true).show()
        }
        val row = LinearLayout(this).apply {
            addView(startBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(endBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        val add = Button(this).apply {
            text = "Dodaj lekcję"
            setOnClickListener {
                val n = name.text.toString().trim()
                if (n.isEmpty() || end <= start) {
                    Toast.makeText(this@MainActivity, "Podaj nazwę i poprawne godziny", Toast.LENGTH_SHORT).show()
                } else {
                    lessons.add(Lesson(daySpinner.selectedItemPosition + 1, start, end, n))
                    name.setText("")
                    changed()
                }
            }
        }
        val send = Button(this).apply {
            text = "Wyślij do zegarka"
            setOnClickListener {
                push()
                Toast.makeText(this@MainActivity, "Wysłano", Toast.LENGTH_SHORT).show()
            }
        }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        root.addView(TextView(this).apply { text = "Plan lekcji (powtarza się co tydzień)"; textSize = 18f })
        root.addView(daySpinner)
        root.addView(name)
        root.addView(row)
        root.addView(add)
        root.addView(send)
        root.addView(list)
        setContentView(ScrollView(this).apply { addView(root) })

        refreshButtons()
        render()
        push()
    }

    private fun refreshButtons() {
        startBtn.text = "Start " + fmt(start)
        endBtn.text = "Koniec " + fmt(end)
    }

    private fun changed() {
        getSharedPreferences("p", MODE_PRIVATE).edit().putString("json", Schedule.toJson(lessons)).apply()
        render()
        push()
    }

    private fun render() {
        list.removeAllViews()
        lessons.sortedWith(compareBy({ it.day }, { it.start })).forEach { l ->
            list.addView(TextView(this).apply {
                text = "${days[l.day - 1]}  ${fmt(l.start)}–${fmt(l.end)}  ${l.name}"
                textSize = 16f
                setPadding(0, dp(10), 0, dp(10))
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setMessage("Usunąć: ${l.name}?")
                        .setPositiveButton("Usuń") { _, _ -> lessons.remove(l); changed() }
                        .setNegativeButton("Anuluj", null)
                        .show()
                }
            })
        }
    }

    private fun push() {
        val req = PutDataMapRequest.create("/schedule").apply {
            dataMap.putString("json", Schedule.toJson(lessons))
            dataMap.putLong("t", System.currentTimeMillis())
        }.asPutDataRequest().setUrgent()
        Wearable.getDataClient(this).putDataItem(req)
    }
}
