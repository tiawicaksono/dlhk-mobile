package dlhk.go.idn.ui.general.notificaiton.component

import dlhk.go.idn.models.TrackNotificationAttribute

interface GeneralNotificationListener {
    fun onItemClick(item: TrackNotificationAttribute, position: Int)
}