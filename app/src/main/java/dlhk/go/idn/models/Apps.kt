package dlhk.go.idn.models

import android.content.Context
import android.os.Build
import dlhk.go.idn.configs.ApplicationSystem


class Apps (
    var applicationSystem: ApplicationSystem?,
    var data: AppsData?
) {
    companion object {
        fun getAppsVersion(context: Context): String {
            val pInfo =
                context.packageManager.getPackageInfo(context.packageName, 0)
                return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    pInfo.longVersionCode.toString()
                } else {
                    pInfo.versionCode.toLong().toString()
                }
        }
    }
}

class AppsData(
    var android: AppsAndroid?,
    var owner: Owner?
)

class AppsAndroid(
    var android_update: Boolean?,
    var whats_new: String?
)

class Owner(
    var departement: String?,
    var region: String?,
    var visi: String?
)