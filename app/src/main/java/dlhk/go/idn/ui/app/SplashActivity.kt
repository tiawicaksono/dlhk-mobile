package dlhk.go.idn.ui.app
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.widget.LinearLayout
import com.github.ybq.android.spinkit.SpinKitView
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.component.UpdateApps
import dlhk.go.idn.configs.*
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.Apps
import dlhk.go.idn.ui.general.MainGeneralActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SplashActivity : BaseActivity(){
    var handler: Handler = Handler()
    var handlerIgnoreUpdate: Handler = Handler()
    lateinit var body: LinearLayout
    lateinit var loading: SpinKitView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.splash_screen)
        body = findViewById(R.id.body)
        loading = findViewById(R.id.spin_kit)
        Transition.fadeIn(body, this)
        handler.postDelayed({
            checkApps()
        }, 2000)
    }

    private fun toMainGeneral() {
        val intent = Intent(this@SplashActivity, MainGeneralActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun toMainAdmin() {
        val intent = Intent(this@SplashActivity, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onBackPressed() {}
    private fun next() {
        if (SessionManager.getToken(this@SplashActivity)?.isNotEmpty()!!){
            if (SessionManager.getUser(this@SplashActivity)?.role == "P"){
                toMainGeneral()
            } else {
             toMainAdmin()
            }
        } else {
            val intent = Intent(this@SplashActivity, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun maintenance() {
        val intent = Intent(this@SplashActivity, MaintenanceActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun openAppOnPlayStore() {
        val intent = Intent()
        intent.action = Intent.ACTION_VIEW
        intent.data = Uri.parse(ApplicationConfig.MARKET_URL)
        startActivity(intent)
        finish()
    }

    private fun updateApps(whatsNew: String) {
        val updateApps = UpdateApps.Builder(this@SplashActivity,
            whatsNew, object  : UpdateApps.OnClickListener{
                override fun onUpdateNow() {
                    handler.postDelayed({
                        openAppOnPlayStore()
                    }, 900)
                }

                override fun onIgnore() {
                    handler.postDelayed({
                        next()
                    }, 900)
                }

            }
        ).build()
        updateApps.showPopWin(this@SplashActivity)
    }

    /*
       * API REQUEST
       * */
    private fun checkApps(){
        if (InternetConnection.checkConnection(this@SplashActivity)){
            val postRepository = Repository.create()
            postRepository.checkApps(
                Apps.getAppsVersion(this@SplashActivity)
            ).enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) { onFailure(t) }
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        onResponse(response, true)
                    }
                })
        } else this@SplashActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun onFailure(t: Throwable) {
        Transition.fadeOut(loading, this)
        ToastNotification.show(this@SplashActivity, getString(R.string.terjadi_kesalahan_coba_lagi))
    }
    private fun onResponse(response: Response<JsonObject>, isProfile: Boolean) {
        Transition.fadeOut(loading, this)
        if (response.isSuccessful){
            val apps = Gson().fromJson(response.body(), Apps::class.java)
            if (apps?.applicationSystem?.code == ResponseStatus.MAINTENANCE){
                maintenance()
            } else {
                apps?.data?.android?.android_update?.let {
                    if (it) {
                        apps.data?.android?.whats_new?.let {new ->
                            updateApps(new)
                        }
                    } else {
                        next()
                    }
                }
            }
        } else {  Log.e("GET_GROUP_ERR", response.message()) }
    }

}