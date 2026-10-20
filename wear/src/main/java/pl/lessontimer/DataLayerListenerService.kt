package pl.lessontimer

import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService

class DataLayerListenerService : WearableListenerService() {
    override fun onDataChanged(events: DataEventBuffer) {
        for (e in events) {
            if (e.type == DataEvent.TYPE_CHANGED && e.dataItem.uri.path == "/schedule") {
                val json = DataMapItem.fromDataItem(e.dataItem).dataMap.getString("json") ?: "[]"
                Store.save(this, json)
            }
        }
    }
}
