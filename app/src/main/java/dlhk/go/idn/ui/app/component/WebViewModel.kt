package dlhk.go.idn.ui.app.component

import android.app.Activity
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import dlhk.go.idn.base.BaseViewModel
import dlhk.go.idn.component.Alert
import dlhk.go.idn.configs.InternetConnection
import dlhk.go.idn.configs.Repository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class WebViewModel: BaseViewModel() {
    private var _privacyPolice: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var _logout: MutableLiveData<Response<JsonObject>> = MutableLiveData()

    fun getPrivacyPolice() : MutableLiveData<Response<JsonObject>> {
        return  _privacyPolice
    }


    /*
    * Api
    * */
    fun apiPrivacyPolice(activity: Activity){
        getLoading().postValue(true)
        if (InternetConnection.checkConnection(activity)){
            val postRepository = Repository.create()
            postRepository.privacyPolice()
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        getLoading().postValue(false)
                        getError().postValue(true) }
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getLoading().postValue(false)
                        getPrivacyPolice().postValue(response)
                    }
                })
        } else activity.let { Alert.noConnectionDialog(it) }
    }

}