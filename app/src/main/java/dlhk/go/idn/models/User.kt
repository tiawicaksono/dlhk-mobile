package dlhk.go.idn.models


import android.app.Activity
import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.SessionManager
import dlhk.go.idn.utils.Constants

data class User (
    var applicationSystem: ApplicationSystem?,
    var data: MUserData?
)

data class MUserData (
    var user: MUser?,
    var users: MutableList<MUser>?,
    var token: MUserToken?
)

data class MUser (
    var id: Int?,
    var email: String?,
    var nama: String?,
    var role: String?,
    var nik: String?,
    var no_telepon: String?,
    var alamat: String?,
    var division_code: String?,
    var sub_division_code: String?
) {
    companion object {
        fun getRole(activity: Activity): String {
            return SessionManager.getUser(activity)?.role.toString()
        }

        fun isAdmin(activity: Activity) : Boolean {
            return SessionManager.getUser(activity)?.role.toString() == Constants.ADMIN || SessionManager.getUser(activity)?.role.toString() == Constants.SUPER_ADMIN
        }
    }
}

data class MUserToken (
    var token: String?
)