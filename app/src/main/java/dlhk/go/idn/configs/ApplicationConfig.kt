package dlhk.go.idn.configs

class ApplicationConfig {
    companion object {
        private const val API_VERSION = "v2/"

//        PRODUCTION
        private const val BASE_URL = "http://103.146.132.198/elingk/public/"

//        DEVELOPMENT
//        private const val BASE_URL = "http://192.168.0.12:8000/"

        const val API_URL = BASE_URL + API_VERSION
        const val BASE_MEDIA_URL = BASE_URL+"media/"

//        PATH MEDIA
        const val MEDIA_NEWS = "news/"

        const val DEBUG = false
        const val FCM_SERVER_KEY = "AAAAP3Mx8kA:APA91bFTFM1tw0OaNO0adlC8x89CZ7R9_nP8BDiU0JQ6MpncIhMWuiwFKU0hFTGtFGTTP5ziuxfip6Vt-2rwdScHQGkgW9zhOXTVt7czJw78ZPfXr3mr9YXZqUl76Kub9IRh2IXBxfNI"
        const val MARKET_URL = "https://play.google.com/store/apps/details?id=dlhk.go.idn"
        const val SURVEY_SKM_URL = "http://ikm.sidoarjokab.go.id/opd/109?survey_user_id=2021073109"

    }
}