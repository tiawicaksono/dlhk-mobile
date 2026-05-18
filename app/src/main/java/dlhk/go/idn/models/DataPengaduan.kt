package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.DataProvider

data class DataPengaduanResponse(
    var applicationSystem: ApplicationSystem?,
    var data: DataPengaduan?
)

data class ComplaintDetailResponse(
    var applicationSystem: ApplicationSystem?,
    var data: ComplaintDetailData?
)

data class ComplaintDetailData(
    var detail: ComplaintItemsForDetail?
)

data class ComplaintItemsForDetail(
    var id: String,
    var id_pengadu: Int,
    var lokasi: String,
    var alamat: String,
    var pengaduan: String,
    var status: String,
    var created_at: String,
    var updated_at: String,
    var id_teknisi: Int,
    var id_media_pengaduan: Int,
    var id_media_selesai: Int,
    var latlon: String,
    var media: Media,
    var proof_completed: Media?,
    var reporter: MUser?,
    var officer: DivisionData?,
    var division: String?,
    var done_by: MUser?,
    var deadline: String?,
    var reject_note: String?,
    var finish_at: String?,
    var finish_note: String?
)

data class ComplaintItems(
    var id: String,
    var id_pengadu: Int,
    var lokasi: String,
    var alamat: String,
    var pengaduan: String,
    var status: String,
    var created_at: String,
    var updated_at: String,
    var id_teknisi: Int,
    var id_media_pengaduan: Int,
    var id_media_selesai: Int,
    var latlon: String,
    var media: MutableList<Media>,
    var reporter: MUser?,
    var user: MUser?,
    var division: DivisionData?,
    var done_by: MUser?,
    var deadline: String?,
    var reject_note: String?,
    var finish_at: String?,
    var finish_note: String?
){
    fun ComplaintItems(pengaduan: String, alamat: String, created_at: String, user: MUser?) {
        this.pengaduan = pengaduan
        this.alamat = alamat
        this.created_at = created_at
        this.user = user
    }
}
class DataPengaduan (
    var total: Total?,
    var attribute: MutableList<ComplaintItems>?,
    var dataProvider: DataProvider?
) {
    companion object {
        const val STATUS_TOTAL = "T"
        const val STATUS_NEW = "A"
        const val STATUS_PROGRESS = "P"
        const val STATUS_DONE = "S"
        const val STATUS_ACCEPTED = "F"
        const val STATUS_AD_FORWARDED = "G"
        const val STATUS_REJECTED = "R"
    }
}