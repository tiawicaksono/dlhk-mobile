package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem

class Dashboard (
    var applicationSystem: ApplicationSystem?,
    var data: DashboardData?
    )

class DashboardData (
    var complaint: DashboardComplaintCount?
)

class DashboardComplaintCount(
    var total: Int?,
    var new: Int?,
    var progress: Int?,
    var done: Int?,
    var accept: Int?,
    var reject: Int?
)