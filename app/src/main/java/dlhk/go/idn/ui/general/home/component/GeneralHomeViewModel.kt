package dlhk.go.idn.ui.general.home.component

import android.util.Log
import androidx.core.content.ContextCompat
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewModel
import dlhk.go.idn.component.Alert
import dlhk.go.idn.configs.InternetConnection
import dlhk.go.idn.configs.Repository
import dlhk.go.idn.configs.SessionManager
import dlhk.go.idn.models.GeneralHomeMenu
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GeneralHomeViewModel : BaseViewModel() {

    fun getMenus() : MutableList<GeneralHomeMenu>{
        val menus: MutableList<GeneralHomeMenu> = mutableListOf()
//        menus.add(GeneralHomeMenu(1, "Warta Sidoarjo", ContextCompat.getDrawable(getActivity(), R.drawable.ic_menu_warta)))
        menus.add(GeneralHomeMenu(GeneralHomeMenu.ID_DLHK_RESPON, "DLHK Respon", ContextCompat.getDrawable(getActivity(), R.drawable.ic_menu_dlhk_response)))
        menus.add(GeneralHomeMenu(GeneralHomeMenu.ID_TAMAN, "Taman", ContextCompat.getDrawable(getActivity(), R.drawable.ic_menu_park)))
        menus.add(GeneralHomeMenu(GeneralHomeMenu.ID_PROFILE, "Profil LH", ContextCompat.getDrawable(getActivity(), R.drawable.ic_menu_profile_lhk)))
        menus.add(GeneralHomeMenu(GeneralHomeMenu.ID_DLHK_SIAGA, "DLHK Siaga", ContextCompat.getDrawable(getActivity(), R.drawable.ic_menu_dlhk_siaga)))
        menus.add(GeneralHomeMenu(GeneralHomeMenu.ID_DLHK_LACAK, "DLHK Lacak", ContextCompat.getDrawable(getActivity(), R.drawable.ic_menu_dlhk_trace)))
        menus.add(GeneralHomeMenu(GeneralHomeMenu.ID_LAYANAN, "Layanan", ContextCompat.getDrawable(getActivity(), R.drawable.ic_menu_layanan)))
        menus.add(GeneralHomeMenu(GeneralHomeMenu.ID_DLHK_SURVEY, "DLHK Survey", ContextCompat.getDrawable(getActivity(), R.drawable.ic_menu_dlhk_survey)))
        menus.add(GeneralHomeMenu(GeneralHomeMenu.ID_LAPOR_VIDEO, "Lapor Video", ContextCompat.getDrawable(getActivity(), R.drawable.ic_menu_lapor_video)))
//        menus.add(GeneralHomeMenu(7, "Lainnya", ContextCompat.getDrawable(getActivity(), R.drawable.ic_menu_others)))
        return menus
    }

    /** Api*/
    fun apiGetHighlight() {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.highlights(
                SessionManager.getToken(getActivity()).toString())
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

    fun apiGetNews(current: String = "0"){
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.berita(current)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getLoading().postValue(false)
                        getSuccess().postValue(response)
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }
}