package dlhk.go.idn.ui.general.notificaiton.component

import android.util.Log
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

class GeneralNotificationViewModel : BaseViewModel() {
    private var reqNotification: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var reqRead: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var reqUnRead: MutableLiveData<Response<JsonObject>> = MutableLiveData()

    fun getReqNotification() : MutableLiveData<Response<JsonObject>> {
        return  reqNotification
    }

    fun getReqRead() : MutableLiveData<Response<JsonObject>> {
        return  reqRead
    }

    fun getReqUnRead() : MutableLiveData<Response<JsonObject>> {
        return  reqUnRead
    }


    /*
    * Api
    * */

    fun apiGetNotification(be_read: Boolean, current: String = "0"){
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            SessionManager.getToken(getActivity())?.let { t ->
                SessionManager.getUser(getActivity())?.let {
                    it.id?.let { user_id ->
                        val postRepository = Repository.create()
                        postRepository.getNotification(t, user_id, current, be_read)
                            .enqueue(object : Callback<JsonObject> {
                                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                                    Log.v("ERROR", t.message!!)
                                    getLoading().postValue(false)
                                }

                                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                                    getLoading().postValue(false)
                                    if (be_read) getReqRead().postValue(response)
                                    else getReqUnRead().postValue(response)
                                }
                            })
                    }
                }
            }
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }
}