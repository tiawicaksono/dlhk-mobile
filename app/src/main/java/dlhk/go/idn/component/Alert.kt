package dlhk.go.idn.component

import android.app.Activity
import android.app.Dialog
import android.view.Window
import android.widget.TextView
import dlhk.go.idn.R

class Alert {
    companion object {
        fun noConnectionDialog(activity: Activity) {
            val dialog = Dialog(activity)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setCancelable(true)
            dialog.setContentView(R.layout.no_internet_connection)
            val body = dialog.findViewById(R.id.message) as TextView
            dialog.show()

        }
    }
}