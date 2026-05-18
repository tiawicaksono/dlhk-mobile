package dlhk.go.idn.ui.complaint.component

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

class ComplaintDetailViewModel : BaseViewModel() {
    private var reqDetail: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var videoUri = ""

    fun setVideoUri(videoUri: String) {
        this.videoUri = videoUri
    }

    fun getVideoUri() : String {
        return videoUri
    }

    fun getReqDetail() : MutableLiveData<Response<JsonObject>> {
        return  reqDetail
    }

    /*
    * Api
    * */

    fun apiGetDetail(complaintId: String) {
        if (InternetConnection.checkConnection(getActivity())){
            SessionManager.getToken(getActivity())?.let { token ->
                getLoading().postValue(true)
                val postRepository = Repository.create()
                postRepository.getReportDetail(complaintId, token)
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
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }
}