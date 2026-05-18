package dlhk.go.idn.models

import android.content.Context
import android.provider.Settings
import android.provider.Settings.Secure.ANDROID_ID

class Device {
    companion object {
        fun getDeviceId(activity: Context) : String {
            var deviceId = ""
            deviceId = Settings.Secure.getString(activity.contentResolver, ANDROID_ID)
            return deviceId
        }
    }
}