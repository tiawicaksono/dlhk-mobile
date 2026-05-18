package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.DataProvider

data class DivisionActivitiesResponse(
    var applicationSystem: ApplicationSystem?,
    var data: DivisionActivities?
)
class DivisionActivities (
    var dataProvider: DataProvider?,
    var attribute: List<ComplaintItems>?
) {
    companion object {
        const val STATUS_TOTAL = "T"
        const val STATUS_NEW = "A"
        const val STATUS_PROGRESS = "P"
        const val STATUS_DONE = "S"
        const val STATUS_ACCEPTED = "F"
        const val STATUS_REJECTED = "R"
    }
}