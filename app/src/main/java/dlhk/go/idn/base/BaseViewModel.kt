package dlhk.go.idn.base

import android.app.Activity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.JsonObject
import retrofit2.Response

open class BaseViewModel : ViewModel() {
    private lateinit var activity: Activity
    private var success: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var loading: MutableLiveData<Boolean> = MutableLiveData()
    private var error: MutableLiveData<Boolean> = MutableLiveData()

    fun setActivity(activity: Activity) {
        this.activity = activity
    }

    fun getActivity(): Activity {
        return activity
    }

    fun getSuccess() : MutableLiveData<Response<JsonObject>> {
        return  success
    }

    fun getLoading(): MutableLiveData<Boolean> {
        return loading
    }

    fun getError(): MutableLiveData<Boolean> {
        return error
    }
}