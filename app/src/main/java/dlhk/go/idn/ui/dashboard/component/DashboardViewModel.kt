package dlhk.go.idn.ui.dashboard.component

import android.app.Activity
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import dlhk.go.idn.base.BaseViewModel
import dlhk.go.idn.component.Alert
import dlhk.go.idn.configs.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DashboardViewModel: BaseViewModel() {
    private var _complainData: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var _newComplaint: MutableLiveData<Response<JsonObject>> = MutableLiveData()

    fun getComplaintData() : MutableLiveData<Response<JsonObject>> {
        return  _complainData
    }

    fun getNewComplaint() : MutableLiveData<Response<JsonObject>> {
        return  _newComplaint
    }
    /*
    * Api
    * */

    fun apiComplaintData(activity: Activity){
        if (InternetConnection.checkConnection(activity)){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.dashboard(
                SessionManager.getToken(activity).toString(),
                SessionManager.getUser(activity)?.role.toString(),
                SessionManager.getUser(activity)?.division_code.toString()
            )
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getLoading().postValue(false)
                        getComplaintData().postValue(response)
                    }
                })
        } else activity.let { Alert.noConnectionDialog(it) }
    }

    fun apiNewComplaint(activity: Activity, status: String = "A", current: String = "0"){
        if (InternetConnection.checkConnection(activity)){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            val dateSelected = ""
            val orderBy = DataProvider.DESC
            postRepository.dataPju(
                SessionManager.getToken(activity).toString(), status, "","",
                current, dateSelected, orderBy)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getLoading().postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                        getNewComplaint().postValue(response)
                    }
                })
        } else activity.let { Alert.noConnectionDialog(it) }
    }

    fun apiReportAdminDivision(current: String, status: String){
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()

            postRepository.dataAdminDivision(
                SessionManager.getToken(getActivity()).toString(), status, "",
                current,
                SessionManager.getUser(getActivity())?.division_code.toString())
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {getLoading().postValue(false)
                        getLoading().postValue(false)
                        getNewComplaint().postValue(response)
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }
}