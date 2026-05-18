package dlhk.go.idn.models

data class Media (
    var id: Int,
    var nama: String,
    var ukuran: String,
    var mime: String,
    var tipe: String,
    var extension: String,
    var id_user: Int,
    var created_at: String,
    var updated_at: String,
    var status: String,
    var pengaduan_pju_id: String,
    var pengaduan_taman_id: String,
    var pengaduan_lain_id: String
) {
    companion object {
        const val TYPE_IMAGE = "image"
    }
}

data class Photos(
    var url: String
)