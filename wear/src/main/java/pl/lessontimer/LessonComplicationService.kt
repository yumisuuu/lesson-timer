package pl.lessontimer

import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.CountDownTimeReference
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.data.TimeDifferenceComplicationText
import androidx.wear.watchface.complications.data.TimeDifferenceStyle
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceService
import androidx.wear.watchface.complications.datasource.ComplicationDataTimeline
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.TimeInterval
import androidx.wear.watchface.complications.datasource.TimelineEntry
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * Widżet na tarczę: liczba minut do następnej przerwy / lekcji.
 * Odliczanie rysuje system (TimeDifferenceComplicationText), więc działa bez telefonu,
 * bez internetu i nie zużywa baterii na ręczne odświeżanie.
 */
class LessonComplicationService : ComplicationDataSourceService() {

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        val now = LocalDateTime.now()
        return build(type, Schedule.Segment(now, now.plusMinutes(32), "do przerwy", "Matematyka"))
    }

    override fun onComplicationRequest(request: ComplicationRequest, listener: ComplicationRequestListener) {
        val lessons = Schedule.parse(getSharedPreferences("p", MODE_PRIVATE).getString("json", null))
        val now = LocalDateTime.now()
        val zone = ZoneId.systemDefault()
        val default = build(request.complicationType, null)
        if (default == null) {
            listener.onComplicationData(null)
            return
        }
        val entries = Schedule.upcoming(lessons, now).mapNotNull { s ->
            build(request.complicationType, s)?.let {
                TimelineEntry(
                    TimeInterval(s.from.atZone(zone).toInstant(), s.to.atZone(zone).toInstant()),
                    it
                )
            }
        }
        listener.onComplicationDataTimeline(ComplicationDataTimeline(default, entries))
    }

    private fun build(type: ComplicationType, s: Schedule.Segment?): ComplicationData? {
        val desc = PlainComplicationText.Builder("Czas do przerwy lub lekcji").build()
        if (s == null) {
            return when (type) {
                ComplicationType.SHORT_TEXT ->
                    ShortTextComplicationData.Builder(PlainComplicationText.Builder("--").build(), desc).build()
                ComplicationType.LONG_TEXT ->
                    LongTextComplicationData.Builder(PlainComplicationText.Builder("Brak lekcji").build(), desc).build()
                else -> null
            }
        }
        val end = s.to.atZone(ZoneId.systemDefault()).toInstant()
        val countdown = TimeDifferenceComplicationText.Builder(
            TimeDifferenceStyle.SHORT_SINGLE_UNIT,
            CountDownTimeReference(end)
        ).setMinimumTimeUnit(TimeUnit.MINUTES).build()
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(countdown, desc).build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(countdown, desc)
                .setTitle(PlainComplicationText.Builder("${s.label}: ${s.next ?: "koniec"}").build())
                .build()
            else -> null
        }
    }
}
