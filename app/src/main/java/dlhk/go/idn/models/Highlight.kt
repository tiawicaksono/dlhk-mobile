package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.DataProvider


data class HighlightList (
    var applicationSystem: ApplicationSystem,
    var data: HighlightData?
)

data class HighlightData (
    var attribute: List<Highlight>?,
    var dataProvider: DataProvider
)


data class Highlight (
    var id: Int,
    var judul: String,
    var deskripsi: String,
    var link: String,
    var highlight: Int,
    var status: String,
    var media: MutableList<Media>,
    var created_at: String,
    var updated_at: String
)