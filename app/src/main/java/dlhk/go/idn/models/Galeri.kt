package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.DataProvider

data class GalleryList (
    var applicationSystem: ApplicationSystem,
    var data: GalleryData
)

data class GalleryData(
    var attribute: List<Galeri>,
    var dataProvider: DataProvider
)

data class Galeri (
    var id: Int,
    var judul: String,
    var deskripsi: String,
    var status: String,
    var media: MutableList<Media>,
    var created_at: String,
    var updated_at: String
)