package dlhk.go.idn.ui.profile.component

import android.app.Activity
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

class PersonalDataViewModel: BaseViewModel() {

    private var reqDetail: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var reqEdit: MutableLiveData<Response<JsonObject>> = MutableLiveData()

    fun getReqDetail() : MutableLiveData<Response<JsonObject>> {
        return  reqDetail
    }

    fun getReqEdit() : MutableLiveData<Response<JsonObject>> {
        return  reqEdit
    }

    /*
    * Api
    * */

    fun apiGetDetail(activity: Activity,
                                id: Int) {
        if (InternetConnection.checkConnection(activity)){
            SessionManager.getToken(activity)?.let { token ->
                getLoading().postValue(true)
                val postRepository = Repository.create()
                postRepository.userDetail(id, token)
                    .enqueue(object : Callback<JsonObject> {
                        override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                            Log.v("ERROR", t.message!!)
                            getLoading().postValue(false)
                        }

                        override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                            getLoading().postValue(false)
                            getReqDetail().postValue(response)
                        }
                    })
            }
        } else activity.let { Alert.noConnectionDialog(it) }
    }

    fun apiUpdateProfile(activity: Activity,
                         id: Int,
                         name: String,
                         nik: String,
                         phoneNumber: String,
                         email: String) {
        if (InternetConnection.checkConnection(activity)){
            SessionManager.getToken(activity)?.let { token ->
                getLoading().postValue(true)
                val postRepository = Repository.create()
                postRepository.userEdit(id,
                    token,
                    name, nik, phoneNumber, email)

                    .enqueue(object : Callback<JsonObject> {
                        override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                            Log.v("ERROR", t.message!!)
                            getLoading().postValue(false)
                        }

                        override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                            getLoading().postValue(false)
                            getReqEdit().postValue(response)
                        }
                    })
            }
        } else activity.let { Alert.noConnectionDialog(it) }
    }
}