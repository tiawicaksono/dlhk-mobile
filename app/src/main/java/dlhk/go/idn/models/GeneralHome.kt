package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.DataProvider


data class GeneralHomeList (
    var applicationSystem: ApplicationSystem,
    var data: InformationData?
)

data class GeneralHomeData (
    var attribute: List<Information>?,
    var dataProvider: DataProvider
)


data class GeneralHome (
    var id: Int,
    var type: String,
    var highlights: MutableList<Information>,
    var menus: MutableList<GeneralHomeMenu>,
    var news: MutableList<Information>
) {
    companion object {
        const val TYPE_WELCOME = "W"
        const val TYPE_HIGHLIGHT = "H"
        const val TYPE_MENUS = "M"
        const val TYPE_NEWS = "N"
    }
}