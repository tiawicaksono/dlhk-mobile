package dlhk.go.idn.ui.general.notificaiton.component

import dlhk.go.idn.models.TrackNotificationAttribute

interface ItemNotificationListener {
    fun onItemClick(item: TrackNotificationAttribute, position: Int)
    fun onItemClick(item: TrackNotificationAttribute)
}