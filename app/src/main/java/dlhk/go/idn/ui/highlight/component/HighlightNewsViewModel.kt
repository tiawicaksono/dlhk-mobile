package dlhk.go.idn.ui.highlight.component

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewModel
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.models.Highlight
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HighlightNewsViewModel: BaseViewModel() {

    private lateinit var highlight: Highlight
    private var highlightList: MutableList<Highlight> = mutableListOf()
    private var reqDelete: MutableLiveData<Boolean> = MutableLiveData()
    private var reqCreate: MutableLiveData<Boolean> = MutableLiveData()
    private var reqEdit: MutableLiveData<Boolean> = MutableLiveData()

    fun setHighlight(highlight: Highlight) {
        this.highlight = highlight
    }

    fun getHighlight() : Highlight {
        return highlight
    }

    fun setHighlightList(highlightList: MutableList<Highlight>) {
        this.highlightList = highlightList
    }

    fun getHighlightList() : MutableList<Highlight> {
        return highlightList
    }

    fun getReqDelete(): MutableLiveData<Boolean> {
        return reqDelete
    }

    fun getReqCreate(): MutableLiveData<Boolean> {
        return reqCreate
    }

    fun getReqEdit(): MutableLiveData<Boolean> {
        return reqEdit
    }

    /**
     * Api
     * */

    fun apiCreateHighlight(link: String, pImage: MultipartBody.Part){
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.createHighlight(
                RequestBody.create(MediaType.parse("text/plain"), SessionManager.getToken(getActivity()).toString()),
                RequestBody.create(MediaType.parse("text/plain"), link),
                pImage)
                .enqueue(object : Callback<JsonObject> {

                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        ToastNotification.show(getActivity(),
                            getActivity().getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getLoading().postValue(false)
                        getReqCreate().postValue(response.isSuccessful)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else Alert.noConnectionDialog(getActivity())
    }

    fun apiEditHighlight(id: Int, highlight: Int, link: String){
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.editHighlight(
                RequestBody.create(MediaType.parse("text/plain"), SessionManager.getToken(getActivity()).toString()),
                RequestBody.create(MediaType.parse("text/plain"), id.toString()),
                RequestBody.create(MediaType.parse("text/plain"), highlight.toString()),
                RequestBody.create(MediaType.parse("text/plain"), link))
                .enqueue(object : Callback<JsonObject> {

                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        ToastNotification.show(getActivity(),
                            getActivity().getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getLoading().postValue(false)
                        getReqEdit().postValue(response.isSuccessful)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else Alert.noConnectionDialog(getActivity())
    }

    fun apiGetHighlightNews(){
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            SessionManager.getToken(getActivity())?.let {
                postRepository.highlights(it)
                    .enqueue(object : Callback<JsonObject> {
                        override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                            Log.v("ERROR", t.message!!)
                            getLoading().postValue(false)
                            ToastNotification.show(getActivity(),
                                getActivity().getString(R.string.terjadi_kesalahan_coba_lagi))
                        }

                        override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                            getLoading().postValue(false)
                            getSuccess().postValue(response)
                        }
                    })
            }
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }

    fun apiDeleteNews(id: Int){
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.highlightDelete(
                SessionManager.getToken(getActivity()).toString(),
                id)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        ToastNotification.show(getActivity(),
                            getActivity().getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getLoading().postValue(false)
                        getReqDelete().postValue(true)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }
}