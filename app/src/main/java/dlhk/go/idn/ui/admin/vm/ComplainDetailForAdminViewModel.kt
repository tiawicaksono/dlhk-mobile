package dlhk.go.idn.ui.admin.vm

import androidx.lifecycle.ViewModel
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.utils.DateUtils

class ComplainDetailForAdminViewModel: ViewModel() {
    var dataPengaduan: ComplaintItems? = null
    private lateinit var extension: String
    private lateinit var imgUrl: String
    private lateinit var videoUrl: String

    fun setExtension(extension: String) {
        this.extension = extension
    }

    fun getExtension() : String {
        return extension
    }

    fun setImgUrl(url: String) {
        imgUrl = url
    }

    fun getImgUrl() : String {
        return imgUrl
    }

    fun setVideoUrl(url: String) {
        videoUrl = url
    }

    fun getVideoUrl() : String {
        return videoUrl
    }

    fun getLocation(): String {
        return "${dataPengaduan?.lokasi} ${dataPengaduan?.alamat}"
    }
    fun getComplaintDate(): String {
        return dataPengaduan?.created_at?.let { DateUtils.fullDateTime(it) } ?: ""
    }

    fun getComplainerName(): String {
        return dataPengaduan?.user?.nama.toString()
    }
}