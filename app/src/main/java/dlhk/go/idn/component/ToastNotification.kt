package dlhk.go.idn.component

import android.app.Activity

class ToastNotification {
    companion object {
        fun show(activity: Activity, message: String) {
            android.widget.Toast.makeText(activity,
                message,
                android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}