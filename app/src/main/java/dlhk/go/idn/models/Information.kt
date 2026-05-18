package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.DataProvider


data class InformationList (
    var applicationSystem: ApplicationSystem,
    var data: InformationData?
)

data class InformationData (
    var attribute: List<Information>?,
    var dataProvider: DataProvider
)


data class Information (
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