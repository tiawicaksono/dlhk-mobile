package dlhk.go.idn.ui.general.component

import android.app.Activity
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MainGeneralViewModel : ViewModel() {
    private var activity: Activity? = null

    var homeClicked: MutableLiveData<Boolean> = MutableLiveData()
    var traceClicked: MutableLiveData<Boolean> = MutableLiveData()
    var createReportClicked: MutableLiveData<Boolean> = MutableLiveData()
    var notificationClicked: MutableLiveData<Boolean> = MutableLiveData()
    var profileClicked: MutableLiveData<Boolean> = MutableLiveData()

    fun setActivity(activity: Activity) {
        this.activity = activity
    }

    fun setHomeActive(value: Boolean) {
        homeClicked.postValue(true)
    }

    fun setTraceActive(value: Boolean) {
        traceClicked.postValue(true)
    }

    fun setCreateReport() {
        createReportClicked.postValue(true)
    }

    fun setNotificationActive(value: Boolean) {
        notificationClicked.postValue(true)
    }


    fun setProfileActive(value: Boolean) {
        profileClicked.postValue(true)
    }

    fun setLabelNavigationColor(labels: Array<TextView>, c: Int) {
        activity?.let { a ->
            labels.forEach { it.setTextColor(ContextCompat.getColor(a, c))}
        }
    }

    fun changeNavigationIcon(imageViews: Array<ImageView>, i: Int) {
        activity?.let { a ->
            imageViews.forEach { it.setImageDrawable(ContextCompat.getDrawable(a, i))}
        }
    }

}