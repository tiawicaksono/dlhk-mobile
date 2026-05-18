package dlhk.go.idn.ui.survey.admin.critics_suggest

import android.util.Log
import com.google.gson.JsonObject
import dlhk.go.idn.base.BaseViewModel
import dlhk.go.idn.component.Alert
import dlhk.go.idn.configs.InternetConnection
import dlhk.go.idn.configs.Repository
import dlhk.go.idn.configs.SessionManager
import dlhk.go.idn.models.CriticsSuggest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SurveyCriticsSuggestViewModel : BaseViewModel() {

    private var criticsSuggestList: MutableList<CriticsSuggest> = mutableListOf()

    fun getCriticsSuggestList() : MutableList<CriticsSuggest> {
        return criticsSuggestList
    }

    fun setCriticsSuggestList(criticsSuggestList: MutableList<CriticsSuggest>) {
        this.criticsSuggestList = criticsSuggestList
    }

    /**
     * Api
     * */

    fun apiGetCriticsSuggest(current: Int) {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.getCriticsSuggest(
                SessionManager.getToken(getActivity()).toString(),
                current)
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
}