package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem

class TrackNotification(
    var data: TrackNotificationData?,
    var applicationSystem: ApplicationSystem?
)
class TrackNotificationData(
    var attribute: List<TrackNotificationAttribute>?
)

class TrackNotificationAttribute(
    var id: Int?,
    var complaint_id: String?,
    var user_id: Int?,
    var title:String?,
    var description:String?,
    var progress_status:String?,
    var be_read:Boolean?,
    var unix_date:Long?,
    var created_at: String?,
    var updated_at: String?
)
