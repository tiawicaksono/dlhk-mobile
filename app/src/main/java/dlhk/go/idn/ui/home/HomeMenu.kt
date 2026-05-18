package dlhk.go.idn.ui.home

class HomeMenu (
    var id: String,
    var icon: Int,
    var bgColor: Int,
    var labelMenu: String
) {
    companion object {
        const val TIPE_PENGADUAN = "P"
        const val TIPE_MONITOR_PENGADUAN = "MP"
        const val TIPE_INFORMASI = "I"
        const val TIPE_HUBUNGI_KAMI = "HK"
        const val TIPE_TENTANG_KAMI = "TK"
        const val TIPE_GALERI = "G"
    }
}