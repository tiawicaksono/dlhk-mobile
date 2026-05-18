package dlhk.go.idn.ui.app.component

import android.app.Activity
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewModel
import dlhk.go.idn.component.Alert
import dlhk.go.idn.configs.InternetConnection
import dlhk.go.idn.configs.Repository
import dlhk.go.idn.configs.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChangePasswordViewModel: BaseViewModel() {
    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private var reqEdit: MutableLiveData<Response<JsonObject>> = MutableLiveData()

    fun getReqEdit() : MutableLiveData<Response<JsonObject>> {
        return  reqEdit
    }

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

    fun getFirebaseAuthAuth() : FirebaseAuth {
        return auth
    }

    /*
    * Api
    * */

    fun apiChangePassword(activity: Activity,
                         id: Int,
                         newPassword: String,
                         oldPassword: String) {
        if (InternetConnection.checkConnection(activity)){
            SessionManager.getToken(activity)?.let { token ->
                getLoading().postValue(true)
                val postRepository = Repository.create()
                postRepository.changePassword(id,
                    token,
                    newPassword, oldPassword)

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