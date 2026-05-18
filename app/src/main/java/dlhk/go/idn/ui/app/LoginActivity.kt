package dlhk.go.idn.ui.app

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.widget.*
import androidx.core.text.HtmlCompat
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.LoginEmail
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.Device
import dlhk.go.idn.models.User
import dlhk.go.idn.ui.general.MainGeneralActivity
import dlhk.go.idn.ui.registration.RegistrationActivity
import kotlinx.android.synthetic.main.activity_login.*
import kotlinx.android.synthetic.main.loading.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class LoginActivity : BaseActivity(){
    private val LOGIN_GOOGLE = "G"
    private val LOGIN_MANUAL= "M"
    private lateinit var btnLoginEmail: TextView
    private lateinit var btnLoginWithGoogle: FrameLayout
    private lateinit var cbPrivacyPolice: CheckBox

    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    var googleMail = ""

    var handlerLoginEmail: Handler = Handler()
    private var paramEmail= ""
    private var paramPassword= ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        getFCMToken()
        setView()
        configureGoogleAuth()
    }

    fun setView() {
        cbPrivacyPolice = findViewById(R.id.cb_privacy_police)
        btnLoginWithGoogle = findViewById(R.id.buttonGoogle)
        btnLoginEmail = findViewById(R.id.btnLoginEmail)

        cbPrivacyPolice.text = HtmlCompat.fromHtml(getString(R.string.bt_privacy_police), HtmlCompat.FROM_HTML_MODE_LEGACY)
        actionButton()
    }

    private fun configureGoogleAuth() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
        auth = FirebaseAuth.getInstance()
    }

    private fun actionButton () {
        btnLoginWithGoogle.setOnClickListener { loginWithGoogle() }
        btnLoginEmail.setOnClickListener { loginWithEmail() }

        cbPrivacyPolice.setOnCheckedChangeListener { buttonView, isChecked ->
            SessionManager.setAgreePrivacyPolice(isChecked, this)
            if (!isChecked)
                toPrivacyPolice()

        }

    }

    private fun toMain() {
        val intent = Intent(this@LoginActivity, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun toMainGeneral() {
        val intent = Intent(this@LoginActivity, MainGeneralActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun register() {
        val intent = Intent(this@LoginActivity, RegistrationActivity::class.java)
        startActivity(intent)
    }

    private fun forgotPassword() {
        val intent = Intent(this@LoginActivity, ForgotPasswordActivity::class.java)
        startActivity(intent)
    }

    private fun toPrivacyPolice(){
        val intent = Intent(this@LoginActivity, PrivacyPoliceActivity::class.java)
        startActivityForResult(intent, ProtocolCode.REQUEST_PRIVACY_POLICE_CODE)
    }

    private fun loginWithEmail() {
        val loginEmail = LoginEmail.Builder(this@LoginActivity,
            object : LoginEmail.OnClickListener {
                override fun onLoginEmail(email: String?, password: String?) {
                    paramEmail = email!!
                    paramPassword = password!!
                    handlerLoginEmail.postDelayed({
                        apiLogin(LOGIN_MANUAL)
                    }, 1000)
                }

                override fun onForgotPassword() {
                    forgotPassword()
                }

                override fun onRegistration() {
                    register()
                }
            }
            ).build()
        loginEmail.showPopWin(this@LoginActivity)
    }

    private fun loginWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, 100)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                Log.d("LOGIN", "firebaseAuthWithGoogle:" + account.id)
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                Log.w("LOGIN", "Google sign in failed", e)
                updateUI(null)
            }
        } else if (requestCode == ProtocolCode.REQUEST_PRIVACY_POLICE_CODE){
            SessionManager.setAgreePrivacyPolice(true, this)
            cbPrivacyPolice.isChecked = true
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        showProgressBar()
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d("LOGIN", "signInWithCredential:success")
                    val user = auth.currentUser
                    updateUI(user)
                } else {
                    Log.w("LOGIN", "signInWithCredential:failure", task.exception)
                    Snackbar.make(container, "Authentication Failed.", Snackbar.LENGTH_SHORT).show()
                    updateUI(null)
                }
                hideProgressBar()
            }
    }

    private fun updateUI(user: FirebaseUser?) {
        hideProgressBar()
        if (user != null) {
            googleMail = user.email.toString()
            apiLogin(LOGIN_GOOGLE) }
        else   ToastNotification.show(this@LoginActivity, getString(R.string.message_google_account_not_found))
    }
/*
* API REQUEST
* */
    private fun apiLogin(requestType: String){
        if (InternetConnection.checkConnection(this@LoginActivity)){
            showProgressBar()
            val postRepository = Repository.create()
            if (requestType == LOGIN_GOOGLE){
                SessionManager.getFCMToken(this@LoginActivity)?.let {
                    postRepository.loginGoogle(googleMail, it, Device.getDeviceId(this@LoginActivity))
                        .enqueue(object : Callback<JsonObject> {
                            override fun onFailure(call: Call<JsonObject>, t: Throwable) { onFailure(t) }
                            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                                onResponse(response)
                            }
                        })
                }
            } else {
                SessionManager.getFCMToken(this@LoginActivity)?.let {
                    postRepository.login(paramEmail,paramPassword, it, Device.getDeviceId(this@LoginActivity))
                        .enqueue(object : Callback<JsonObject> {
                            override fun onFailure(call: Call<JsonObject>, t: Throwable) { onFailure(t) }
                            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                                onResponse(response)
                            }
                        })
                }
            }
        } else this@LoginActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun onFailure(t: Throwable) {
        Log.v("ERROR", t.message!!)
        hideProgressBar()
        ToastNotification.show(this@LoginActivity, getString(R.string.terjadi_kesalahan_coba_lagi))
    }
    private fun onResponse(response: Response<JsonObject>) {
        hideProgressBar()
        if (response.isSuccessful){
            val user = Gson().fromJson(response.body()?.toString(), User::class.java)
            if (user.applicationSystem!=null){
                if (user.applicationSystem?.code == ResponseStatus.SUCCESS){
                    SessionManager.setUser(user, true,this@LoginActivity)
                    if (user.data?.user?.role == "P") {
                        toMainGeneral()
                    } else {
                        toMain()
                    }
                } else ToastNotification.show(this@LoginActivity, user.applicationSystem?.message.toString())
            }
        } else {  Log.e("GET_GROUP_ERR", response.message()) }
    }
    private fun showProgressBar() { Transition.fadeIn(loading, this) }
    private fun hideProgressBar() { Transition.fadeOut(loading, this) }
}