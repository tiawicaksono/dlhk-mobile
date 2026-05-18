package dlhk.go.idn.models

data class GeneralNotification (
    var id: Int,
    var type: String,
    var read: List<TrackNotificationAttribute>,
    var unRead: List<TrackNotificationAttribute>
) {
    companion object {
        const val TYPE_UNREAD = "U"
        const val TYPE_READ = "R"
    }
}