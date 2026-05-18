package dlhk.go.idn.ui.information

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.InternetConnection
import dlhk.go.idn.configs.Repository
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.databinding.ActivityHubungiKamiBinding
import dlhk.go.idn.models.DLHKProfil
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ContactUsActivity : BaseActivity() {
    private lateinit var binding: ActivityHubungiKamiBinding
    private lateinit var rlProgressBar: RelativeLayout
    private lateinit var lblDLHK:TextView
    private lateinit var tvAlamat: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvTelepon: TextView

    private var dlhkProfil: DLHKProfil? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_hubungi_kami)
        init()
    }

    private fun init() {
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar, getString(R.string.hubungi_kami), R.color.white)
        setView()
    }

    fun setView() {
        rlProgressBar = findViewById(R.id.rlProgressBar)
        lblDLHK = findViewById(R.id.lblDLHK)
        tvAlamat = findViewById(R.id.tvAlamat)
        tvEmail = findViewById(R.id.etEmail)
        tvTelepon = findViewById(R.id.tvTelepon)
        getProfile(View.VISIBLE)
    }

    fun setText(){
        tvAlamat.text = dlhkProfil?.alamat
        tvEmail.text = dlhkProfil?.email
        tvTelepon.text = dlhkProfil?.telp
//        tvFax.text = dlhkProfil?.fax
//        tvHp.text = dlhkProfil?.nomor_hp
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun getProfile(visibility: Int){
        if (InternetConnection.checkConnection(this@ContactUsActivity)){
            rlProgressBar.visibility = visibility
            val postRepository = Repository.create()
            postRepository.dlhkProfil()
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        rlProgressBar.visibility = View.GONE
                        ToastNotification.show(this@ContactUsActivity,
                            getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        rlProgressBar.visibility = View.GONE
                        Log.v("RESPONSE", response.body().toString())
                        if (response.isSuccessful){
                            val applicationSystem = Gson().fromJson(response.body()?.get("applicationSystem")?.toString(),
                                ApplicationSystem::class.java)
                            if (applicationSystem!=null){
                                if (applicationSystem.code == ResponseStatus.SUCCESS){
                                    dlhkProfil = Gson().fromJson(response.body()?.get("data")?.toString(),
                                        DLHKProfil::class.java)
                                    setText()
                                } else ToastNotification.show(this@ContactUsActivity, applicationSystem.message)
                            }
                        } else {  Log.e("GET_GROUP_ERR", response.message()) }
                    }
                })
        } else this@ContactUsActivity.let { Alert.noConnectionDialog(it) }
    }
}