package dlhk.go.idn.ui.park.component

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import dlhk.go.idn.base.BaseViewModel
import dlhk.go.idn.component.Alert
import dlhk.go.idn.configs.InternetConnection
import dlhk.go.idn.configs.Repository
import dlhk.go.idn.configs.SessionManager
import dlhk.go.idn.models.Park
import dlhk.go.idn.models.ParkType
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ParkListViewModel : BaseViewModel() {
    private lateinit var park: Park
    private var parks : MutableList<Park> = mutableListOf()
    private var parkTypes : MutableList<ParkType> = mutableListOf()
    private var parkTypeSelected: String = ""

    private var _reqParks: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var _reqParkType: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var _reqCreatePark: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var _reqUpdatePark: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var _reqDeletePark: MutableLiveData<Response<JsonObject>> = MutableLiveData()

    fun setPark(park : Park ){
        this.park = park
    }

    fun getPark(): Park {
        return park
    }

    fun setParks(parks : MutableList<Park>) {
        this.parks = parks;
    }

    fun getParks(): MutableList<Park> {
        return parks
    }

    fun setParkTypes(parkTypes : MutableList<ParkType>) {
        this.parkTypes = parkTypes;
    }

    fun getParkTypes(): MutableList<ParkType> {
        return parkTypes
    }

    fun setParkTypeSelected(type: String) {
        this.parkTypeSelected = type
    }

    fun getParkTypeSelected() : String {
        return parkTypeSelected
    }


    fun getReqParks() : MutableLiveData<Response<JsonObject>> {
        return  _reqParks
    }

    fun getReqParkType() : MutableLiveData<Response<JsonObject>> {
        return  _reqParkType
    }

    fun getReqCreatePark() : MutableLiveData<Response<JsonObject>> {
        return  _reqCreatePark
    }

    fun getReqUpdatePark() : MutableLiveData<Response<JsonObject>> {
        return  _reqUpdatePark
    }

    fun getReqDeletePark() : MutableLiveData<Response<JsonObject>> {
        return  _reqDeletePark
    }

    /**
     * Api
     * */

    fun apiParkList(current: Int = 0) {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.getParks(
                SessionManager.getToken(getActivity()).toString(), current)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getReqParks().postValue(response)
                        getLoading().postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }

    fun apiParkTypes() {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.getParkTypes(
                SessionManager.getToken(getActivity()).toString())
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getReqParkType().postValue(response)
                        getLoading().postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }

    fun apiCreatePark(park: Park, type: String) {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.createPark(
                SessionManager.getToken(getActivity()).toString(),
                park.name, park.location, type, park.large, park.region)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getReqCreatePark().postValue(response)
                        getLoading().postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }

    fun apiUpdatePark(park: Park, type: String) {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)

            val postRepository = Repository.create()
            postRepository.updatePark(
                SessionManager.getToken(getActivity()).toString(),
            park.id, park.name, park.location, type, park.large, park.region)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getReqUpdatePark().postValue(response)
                        getLoading().postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }

    fun apiDeletePark(id : Int) {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.deletePark(
                SessionManager.getToken(getActivity()).toString(), id)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getReqDeletePark().postValue(response)
                        getLoading().postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }
}