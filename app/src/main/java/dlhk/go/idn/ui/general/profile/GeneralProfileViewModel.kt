package dlhk.go.idn.ui.general.profile

import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewModel
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.InternetConnection
import dlhk.go.idn.configs.Repository
import dlhk.go.idn.configs.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GeneralProfileViewModel : BaseViewModel() {
    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient

    fun configureGoogleAuth() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getActivity().getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(getActivity(), gso)
        auth = FirebaseAuth.getInstance()
    }

    fun getGoogleSignInClient() : GoogleSignInClient {
        return googleSignInClient
    }

    fun getFirebaseAuthAuth() : FirebaseAuth{
        return auth
    }

    fun apiGetProfile(){
        if (InternetConnection.checkConnection(getActivity())){

            val postRepository = Repository.create()
            postRepository.profile(SessionManager.getToken(getActivity()).toString(),
                SessionManager.getUser(getActivity())?.id.toString())
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                        ToastNotification.show(getActivity(), getActivity().getString(R.string.terjadi_kesalahan_coba_lagi))
                    }
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getLoading().postValue(false)
                        getSuccess().postValue(response)
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }

    fun apiExit() {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.logout(SessionManager.getUser(getActivity())?.id.toString())
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                        ToastNotification.show(getActivity(), getActivity().getString(R.string.terjadi_kesalahan_coba_lagi))
                    }
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getLoading().postValue(false)
                        getSuccess().postValue(response)
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }

}