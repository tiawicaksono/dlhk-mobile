package dlhk.go.idn.ui.app.component

import android.app.Activity
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import dlhk.go.idn.base.BaseViewModel
import dlhk.go.idn.component.Alert
import dlhk.go.idn.configs.InternetConnection
import dlhk.go.idn.configs.Repository
import dlhk.go.idn.configs.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainViewModel: BaseViewModel() {
    private var _profile: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var _logout: MutableLiveData<Response<JsonObject>> = MutableLiveData()

    fun getProfile() : MutableLiveData<Response<JsonObject>> {
        return  _profile
    }
    fun getLogout() : MutableLiveData<Response<JsonObject>> {
        return  _logout
    }

    /*
    * Api
    * */
    fun apiProfile(activity: Activity){
        if (InternetConnection.checkConnection(activity)){
            val postRepository = Repository.create()
            postRepository.profile(
                SessionManager.getToken(activity).toString(),
                SessionManager.getUser(activity)?.id.toString())
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) { getError().postValue(true) }
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getProfile().postValue(response)
                    }
                })
        } else activity.let { Alert.noConnectionDialog(it) }
    }
    fun apiLogout(activity: Activity){
        if (InternetConnection.checkConnection(activity)){
            val postRepository = Repository.create()
            postRepository.logout(SessionManager.getUser(activity)?.id.toString())
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) { getError().postValue(true) }
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getLogout().postValue(response)
                    }
                })
        } else activity.let { Alert.noConnectionDialog(it) }
    }
}