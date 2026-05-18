package dlhk.go.idn.ui.dlhk_service.component

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import dlhk.go.idn.base.BaseViewModel
import dlhk.go.idn.component.Alert
import dlhk.go.idn.configs.InternetConnection
import dlhk.go.idn.configs.Repository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DLHKServiceViewModel : BaseViewModel() {

    private var _createDlhkService: MutableLiveData<Response<JsonObject>> = MutableLiveData()

    fun createDlhkService() : MutableLiveData<Response<JsonObject>> {
        return  _createDlhkService
    }

    private var _updateDlhkService: MutableLiveData<Response<JsonObject>> = MutableLiveData()

    fun updateDlhkService() : MutableLiveData<Response<JsonObject>> {
        return  _updateDlhkService
    }

    private var _deleteDlhkService: MutableLiveData<Response<JsonObject>> = MutableLiveData()

    fun deleteDlhkService() : MutableLiveData<Response<JsonObject>> {
        return  _deleteDlhkService
    }

    /**
     * Api
     * */

    fun apiGetDlhkService() {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.getDLHKService()
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getSuccess().postValue(response)
                        getLoading().postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }

    fun apiCreateDlhkService(token: String, name: String, url: String) {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.createDlhkService(token, name, url)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        createDlhkService().postValue(response)
                        getLoading().postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }

    fun apiUpdateDlhkService(token: String, id: Int, name: String, url: String) {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.updateDlhkService(token, id, name, url)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        updateDlhkService().postValue(response)
                        getLoading().postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }

    fun apiDeleteDlhkService(token: String, id: Int) {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.deleteDlhkService(token, id)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        deleteDlhkService().postValue(response)
                        getLoading().postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }
}