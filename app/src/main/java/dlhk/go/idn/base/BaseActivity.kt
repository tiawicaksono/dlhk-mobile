package dlhk.go.idn.base

import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import dlhk.go.idn.R
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.configs.SessionManager
import dlhk.go.idn.models.MUser
import dlhk.go.idn.ui.app.LoginActivity


open class BaseActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    var MUser : MUser? = null
    var token: String = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MUser = SessionManager.getUser(this@BaseActivity)
        token = SessionManager.getToken(this@BaseActivity).toString()
        configureGoogleAuth()
    }

    protected fun changeStatusBar(view: View, color: Int) {
        var flags: Int = view.systemUiVisibility
        val window: Window = window
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            flags = flags or SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            view.systemUiVisibility = flags
        } else {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        }
        window.statusBarColor = ContextCompat.getColor(this, color)
    }

    protected fun setToolbar(title: String) {
        supportActionBar?.title = title
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
    }

    protected fun setToolbar(toolbar: Toolbar, title: String, bgColor: Int) {
        toolbar.setTitleTextColor(ContextCompat.getColor(this, R.color.dark_900))
        setSupportActionBar(toolbar)
        supportActionBar?.title = title
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    bgColor
                )
            )
        )
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        val upArrow = ContextCompat.getDrawable(this, R.drawable.ic_back)
        supportActionBar?.setHomeAsUpIndicator(upArrow)

    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun configureGoogleAuth() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
        auth = FirebaseAuth.getInstance()
    }

    fun isUnauthorized(applicationSystem: ApplicationSystem) {
        ToastNotification.show(this@BaseActivity, applicationSystem.message)
        if (applicationSystem.code == ResponseStatus.UNAUTHORIZED) {
            signOut()
        }
    }

    fun signOut() {
        SessionManager.remove(this@BaseActivity)
        auth.signOut()
        googleSignInClient.signOut().addOnCompleteListener(this) {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }

    fun getFCMToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM", "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }
            val token = task.result
            SessionManager.setFCMToken(token!!, this@BaseActivity)
        })
    }
}