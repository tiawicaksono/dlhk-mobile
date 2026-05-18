package dlhk.go.idn.ui.information

import android.os.Bundle
import android.text.Html
import android.util.Log
import android.view.View
import android.widget.RelativeLayout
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
import dlhk.go.idn.databinding.ActivityTentangKamiBinding
import dlhk.go.idn.models.DLHKProfil
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class AboutUsActivity : BaseActivity() {
    private lateinit var binding: ActivityTentangKamiBinding
    private lateinit var rlProgressBar: RelativeLayout

    private var dlhkProfil: DLHKProfil? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_tentang_kami)
        rlProgressBar = findViewById(R.id.rlProgressBar)
        init()
    }

    private fun init() {
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar, getString(R.string.tentang_kami), R.color.white)
        getProfil(View.VISIBLE)
    }


    fun setText() {
        binding.tvVisi.text = dlhkProfil?.visi
        val misi = dlhkProfil?.misi?.split("|")
        if (misi != null) {
            for ((index, m) in misi.withIndex()){
                binding.tvMisi.append(Html.fromHtml("<b>"+(index+1).toString()+"</b>"))
                binding.tvMisi.append(". ")
                binding.tvMisi.append(m)
                binding.tvMisi.append(".\n")
            }
        }
        binding.tvTugasFungsi.text = Html.fromHtml("<b>"+getString(R.string.tugas_utama)+"</b>")
        binding.tvTugasFungsi.append(": \n\n")
        binding.tvTugasFungsi.append(dlhkProfil?.tugas)
        binding.tvTugasFungsi.append("\n\n")
        val fungsi = dlhkProfil?.fungsi?.split(";")
        if (fungsi != null) {
            binding.tvTugasFungsi.append(Html.fromHtml("<b>"+getString(R.string.fungsi)+"</b>"))
            binding.tvTugasFungsi.append(": \n\n")
            for ((index, f) in fungsi.withIndex()){
                binding.tvTugasFungsi.append(Html.fromHtml("<b>"+(index+1).toString()+"</b>"))
                binding.tvTugasFungsi.append(". ")
                binding.tvTugasFungsi.append(f)
                binding.tvTugasFungsi.append(".\n")
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun getProfil(visibility: Int){
        if (InternetConnection.checkConnection(this@AboutUsActivity)){
            rlProgressBar.visibility = visibility
            val postRepository = Repository.create()
            postRepository.dlhkProfil()
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        rlProgressBar.visibility = View.GONE
                        ToastNotification.show(this@AboutUsActivity,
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
                                } else ToastNotification.show(this@AboutUsActivity, applicationSystem.message)
                            }
                        } else {  Log.e("GET_GROUP_ERR", response.message()) }
                    }
                })
        } else this@AboutUsActivity.let { Alert.noConnectionDialog(it) }
    }

}