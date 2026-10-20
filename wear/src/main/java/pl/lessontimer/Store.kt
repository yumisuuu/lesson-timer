package pl.lessontimer

import android.content.ComponentName
import android.content.Context
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester

object Store {
    /** Zapisuje plan na zegarku i odświeża widżety na tarczy. */
    fun save(ctx: Context, json: String) {
        ctx.getSharedPreferences("p", Context.MODE_PRIVATE).edit().putString("json", json).apply()
        ComplicationDataSourceUpdateRequester
            .create(ctx, ComponentName(ctx, LessonComplicationService::class.java))
            .requestUpdateAll()
    }
}
