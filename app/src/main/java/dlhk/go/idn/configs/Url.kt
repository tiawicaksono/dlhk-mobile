package dlhk.go.idn.configs

class Url {
    companion object {
        const val PRIVACY_POLICE = "privacy-police"
        const val CHECK_APPS = "check-apps"
        const val USER_REGISTER = "daftar"
        const val USER_LOGIN = "login"
        const val USER_LOGIN_GOOGLE = "login-google"
        const val USER_LOGOUT = "logout"
        const val USER_PROFILE = "user-profile"
        const val USERS = "users"
        const val USER_UPDATE_FCM_TOKEN = "user-update-fcm"
        const val REPORT_DETAIL = "report/detail"
        const val REPORT_CREATE = "report/create"
        const val REPORT_ALL = "report/all"
        const val GENERAL_REPORT_ALL = "general/report/all"
        const val REPORT_ADMIN_DIVISION = "report/admin-division"
        const val FORWARD_TO = "complaint-forward-to"
        const val REJECT_COMPLAINT = "complaint-reject"
        const val PENGADUAN_TAMAN = "pengaduan/taman"
        const val PENGADUAN_UMUM = "pengaduan/umum"
        const val DLHK_PROFIL = "dlhk-profil"
        const val BERITA = "berita"
        const val DETAIL_BERITA = "berita/{id}"
        const val CREATE_INFORMATION = "informasi/tambah"
        const val SEMUA_INFORMASI = "informasi/semua"
        const val DETAIL_INFORMASI = "informasi/detail"
        const val DELETE_INFORMATION = "informasi/hapus"
        const val EDIT_INFORMATION = "informasi/ubah"

//        HIGHLIGHT
        const val HIGHLIGHT_ALL = "highlight/all"
        const val HIGHLIGHT_CREATE = "highlight/create"
        const val HIGHLIGHT_EDIT = "highlight/edit"
        const val HIGHLIGHT_DELETE = "highlight/delete"

//        GALERI
        const val GALLERY = "galeri"
        const val DETAIL_GALLERY = "galeri/{id}"
        const val ADD_IMAGE_GALLERY = "galeri/tambah"
        const val ALL_GALLERY = "galeri/semua"
        const val DELETE_GALLERY = "galeri/hapus"
        const val UBAH_GALERI = "galeri/ubah"

//        PROFILE
        const val COMPLETE_REQUIRE_DATA = "complite-require-data"
        const val USER_DETAIL = "user/detail"
        const val USER_EDIT = "user/edit"
        const val CHANGE_PASSWORD = "user/change-password"

        const val DASHBOARD = "dashboard"
//        REFERENCE
        const val DIVISION = "reference/division"
        const val REF_SUB_DIVISION = "reference/sub-division"

//        DIVISION
        const val ACTIVITY = "division/activity"
        const val ACTIVITY_PROCESS = "division/process"
        const val ACTIVITY_BACK_TO_OPEN = "division/back-to-open"
        const val ACTIVITY_FINISH = "division/finish"

//        ADMIN DIVISION
        const val RETURN_TO_ADMIN = "return-to-admin"

//        NOTIFICATION
        const val NOTIFICATION_ALL = "user/notification/all"
        const val NOTIFICATION_READ = "user/notification/read"

//        SURVEY
        const val GET_QUESTION_SURVEY = "survey/get-question"
        const val SUBMIT_SURVEY = "survey/submit"
        const val SURVEY_RESULT = "survey/result"

//        CRITICS SUGGEST
        const val GET_CRITICS_SUGGEST = "critics-suggest/get"
        const val SUBMIT_CRITICS_SUGGEST = "critics-suggest/submit"

 //        PARK
        const val GET_PARKS = "park/getPark"
        const val GET_PARK_TYPES = "park/getType"
        const val GET_PARK_CREATE = "park/create"
        const val GET_PARK_UPDATE = "park/update"
        const val GET_PARK_DELETE = "park/delete"

        const val GET_DLHK_RESPONSE = "general/dlhk-response"
        const val DLHK_SERVICE = "dlhk-service"
        const val DLHK_SERVICE_CREATE = "dlhk-services/create";
        const val DLHK_SERVICE_UPDATE = "dlhk-services/update";
        const val DLHK_SERVICE_DELETE = "dlhk-services/delete";
    }
}