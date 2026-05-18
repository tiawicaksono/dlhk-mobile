package dlhk.go.idn.ui.division.coordinator.component

import dlhk.go.idn.base.BaseViewModel

class CoordinatorActivityViewModel: BaseViewModel() {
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
}