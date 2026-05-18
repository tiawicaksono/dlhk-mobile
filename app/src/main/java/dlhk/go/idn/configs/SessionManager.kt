package dlhk.go.idn.configs

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import dlhk.go.idn.models.User
import dlhk.go.idn.models.MUser

class SessionManager {
    companion object {
        private const val PREF_NAME = "prefMurojaah"
        private const val KEY_TOKEN = "token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "name"
        private const val KEY_USER_EMAIL = "email"
        private const val KEY_USER_ROLE = "role"
        private const val KEY_USER_NIK = "nik"
        private const val KEY_DIVISION_CODE = "divisionCode"
        private const val KEY_SUB_DIVISION_CODE = "subDivisionCode"
        private const val KEY_USER_PHONE_NUMBER = "phone_number"
        private const val KEY_FCM_TOKEN = "fcm_token"
        private const val KEY_PROFICE_POLICE = "privacy_police"
        private var sharedPreferences: SharedPreferences? = null

        fun setUser(user: User, withToken: Boolean, activity: Activity){
            sharedPreferences =  activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor = sharedPreferences?.edit()
            user.data?.user?.id?.let { editor?.putInt(KEY_USER_ID, it) }
            user.data?.user?.email?.let { editor?.putString(KEY_USER_EMAIL, it) }
            user.data?.user?.nama?.let { editor?.putString(KEY_USER_NAME, it) }
            user.data?.user?.role?.let { editor?.putString(KEY_USER_ROLE, it) }
            user.data?.user?.nik?.let { editor?.putString(KEY_USER_NIK, it) }
            user.data?.user?.no_telepon?.let { editor?.putString(KEY_USER_PHONE_NUMBER, it) }
            user.data?.user?.division_code?.let { editor?.putString(KEY_DIVISION_CODE, it) }
            user.data?.user?.sub_division_code?.let { editor?.putString(KEY_SUB_DIVISION_CODE, it) }
            if (withToken) user.data?.token?.token?.let { editor?.putString(KEY_TOKEN, it) }
            editor?.apply()
        }

        fun getUser(activity: Activity): MUser? {
            sharedPreferences =  activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            return MUser(
                sharedPreferences?.getInt(KEY_USER_ID,0)!!,
                sharedPreferences?.getString(KEY_USER_EMAIL,"")!!,
                sharedPreferences?.getString(KEY_USER_NAME,"")!!,
                sharedPreferences?.getString(KEY_USER_ROLE,"")!!,
                sharedPreferences?.getString(KEY_USER_NIK,"")!!,
                sharedPreferences?.getString(KEY_USER_PHONE_NUMBER,"")!!,
                "",
                sharedPreferences?.getString(KEY_DIVISION_CODE,"")!!,
                sharedPreferences?.getString(KEY_SUB_DIVISION_CODE,"")!!
            )
        }

        fun getToken(activity: Activity): String? {
            sharedPreferences =  activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            return sharedPreferences?.getString(KEY_TOKEN,"")!!
        }

        fun setFCMToken(fcmToken: String, activity: Activity){
            sharedPreferences =  activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor = sharedPreferences?.edit()
            editor?.putString(KEY_FCM_TOKEN, fcmToken)
            editor?.apply()
        }

        fun getFCMToken(activity: Activity): String? {
            sharedPreferences =  activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            return sharedPreferences?.getString(KEY_FCM_TOKEN,"")!!
        }

        fun setAgreePrivacyPolice(agree: Boolean, activity: Activity) {
            sharedPreferences = activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor = sharedPreferences?.edit()
            editor?.putBoolean(KEY_PROFICE_POLICE, agree)
            editor?.apply()
        }

        fun getAgreePrivacyPolice(activity: Activity): Boolean {
            sharedPreferences =  activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            sharedPreferences?.getBoolean(KEY_PROFICE_POLICE,false)?.let {
                return it
            } ?: return false
        }

        fun remove(activity: Activity){
            sharedPreferences =  activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor = sharedPreferences?.edit()
            editor?.clear()
            editor?.apply()
        }
    }
}