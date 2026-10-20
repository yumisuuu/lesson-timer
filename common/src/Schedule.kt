package pl.lessontimer

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime

/** day: 1=poniedziałek .. 7=niedziela; start/end: minuty od północy */
data class Lesson(val day: Int, val start: Int, val end: Int, val name: String)

object Schedule {
    /** Odcinek czasu: [from, to) - "label" opisuje na co czekamy, "next" to nazwa następnej lekcji */
    data class Segment(val from: LocalDateTime, val to: LocalDateTime, val label: String, val next: String?)

    fun parse(json: String?): List<Lesson> = try {
        val a = JSONArray(json ?: "[]")
        (0 until a.length()).map {
            val o = a.getJSONObject(it)
            Lesson(o.getInt("d"), o.getInt("s"), o.getInt("e"), o.getString("n"))
        }
    } catch (e: Exception) {
        emptyList()
    }

    fun toJson(l: List<Lesson>): String {
        val a = JSONArray()
        l.forEach { a.put(JSONObject().put("d", it.day).put("s", it.start).put("e", it.end).put("n", it.name)) }
        return a.toString()
    }

    fun segments(all: List<Lesson>, date: LocalDate): List<Segment> {
        val ls = all.filter { it.day == date.dayOfWeek.value }.sortedBy { it.start }
        if (ls.isEmpty()) return emptyList()
        fun at(m: Int) = date.atTime(m / 60, m % 60)
        val out = mutableListOf<Segment>()
        if (ls[0].start > 0) out.add(Segment(date.atStartOfDay(), at(ls[0].start), "do lekcji", ls[0].name))
        ls.forEachIndexed { i, l ->
            val nxt = ls.getOrNull(i + 1)
            out.add(Segment(at(l.start), at(l.end), if (nxt == null) "do końca" else "do przerwy", nxt?.name))
            if (nxt != null && nxt.start > l.end) out.add(Segment(at(l.end), at(nxt.start), "do lekcji", nxt.name))
        }
        return out
    }

    fun upcoming(all: List<Lesson>, now: LocalDateTime, days: Long = 3): List<Segment> =
        (0..days).flatMap { segments(all, now.toLocalDate().plusDays(it)) }.filter { it.to.isAfter(now) }

    fun current(all: List<Lesson>, now: LocalDateTime): Segment? =
        upcoming(all, now, 0).firstOrNull { !now.isBefore(it.from) }
}
