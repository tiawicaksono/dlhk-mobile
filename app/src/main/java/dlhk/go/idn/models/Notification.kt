package dlhk.go.idn.models

class Notification(
    var title: String?,
    var body: String?
)
class NotificationData(
    var title: String?,
    var body: String?,
    var key1:String?
)

class NotificationMessage(
    var to: String?,
    var collapseKey: String?,
    var notification: Notification?,
    var data: NotificationData?
)