package dlhk.go.idn.ui.general.trace.component

import android.app.Activity
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.JsonObject
import dlhk.go.idn.component.Alert
import dlhk.go.idn.configs.InternetConnection
import dlhk.go.idn.configs.Repository
import dlhk.go.idn.configs.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GeneralTraceViewModel : ViewModel() {

    private lateinit var activity: Activity
    private var loading: MutableLiveData<Boolean> = MutableLiveData()
    private var error: MutableLiveData<Boolean> = MutableLiveData()
    private var success: MutableLiveData<Response<JsonObject>> = MutableLiveData()

    fun setActivity(activity: Activity) {
        this.activity = activity
    }

    fun getActivity(): Activity {
        return activity
    }

    fun getLoading() : MutableLiveData<Boolean> {
        return loading
    }

    fun getError() : MutableLiveData<Boolean> {
        return error
    }

    fun getSuccess() : MutableLiveData<Response<JsonObject>> {
        return success
    }

    /**
     * Api
     * */

    fun apiGetReports(current: String, keyword: String = "") {
        if (InternetConnection.checkConnection(getActivity())){
            loading.postValue(true)
            val postRepository = Repository.create()
            postRepository.getGeneralReports(
                SessionManager.getToken(activity).toString(), keyword,
                current)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        loading.postValue(false)
                        error.postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        success.postValue(response)
                        loading.postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }
}