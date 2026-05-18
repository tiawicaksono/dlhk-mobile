package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.DataProvider

data class ParkList(
    val data: ParkData?,
    val applicationSystem: ApplicationSystem
)

data class ParkData(
    val attribute: List<Park>?,
    val dataProvider: DataProvider
)

data class Park (
    var id: Int,
    var name: String,
    var location: String,
    var type: ParkType,
    var large: Double,
    var region: String
    )



data class ParkTypeList(
    val data: ParkTypeData?,
    val applicationSystem: ApplicationSystem
)

data class ParkTypeData(
    val attribute: List<ParkType>?
)


data class ParkType(
    val id: Int,
    var name: String,
    var type: String
) {
    companion object {
        const val TYPE_TAMAN_AKTIF = "TA"
        const val TYPE_PASIF_FASUM = "TPF"
        const val TYPE_PASIF_MEDIAN = "TPM"
        const val TYPE_PASIF_BAHU = "TPB"
        const val TYPE_PASIF_PEDESTRIAN = "TPP"
    }
}