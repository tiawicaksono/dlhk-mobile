package dlhk.go.idn.models

import android.graphics.drawable.Drawable

data class GeneralHomeMenu (
    var id: Int,
    var name: String,
    var icon: Drawable?
) {
    companion object {
        const val ID_DLHK_RESPON = 2
        const val ID_TAMAN = 3
        const val ID_PROFILE = 4
        const val ID_DLHK_SIAGA = 5
        const val ID_DLHK_LACAK = 6
        const val ID_LAYANAN = 7
        const val ID_DLHK_SURVEY = 8
        const val ID_LAPOR_VIDEO= 9
    }
}