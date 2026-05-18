package dlhk.go.idn.ui.profile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.databinding.DataBindingUtil.setContentView
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.ActivityEditProfileBinding
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.User
import dlhk.go.idn.ui.app.MainActivity
import kotlinx.android.synthetic.main.loading.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class EditProfileActivity : BaseActivity() {
    private lateinit var bind : ActivityEditProfileBinding
    private var isEditProfile: Boolean? = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = setContentView(this, R.layout.activity_edit_profile)
        bind.user = MUser
        bind.activity = this
        supportActionBar?.title = intent.getStringExtra("title")
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        isEditProfile = intent.getBooleanExtra("isEditProfile", false)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    fun buttonUpdate() {
        if (bind.user?.nama.isNullOrEmpty()){
            bind.etName.error = getString(R.string.hint_entry_full_name)
        } else {
            if (bind.user?.nik.isNullOrEmpty()){
                bind.etNIK.error = getString(R.string.hint_entry_nik)
            } else {
                if (bind.user?.nik?.length != 16){
                    bind.etNIK.error = getString(R.string.nik_harus_16_angka)
                } else {
                    if (bind.user?.no_telepon.isNullOrEmpty()){
                        bind.etPhoneNumber.error = getString(R.string.hint_entry_phone_number)
                    } else {
                        apiUpdateProfile()
                    }
                }
            }
        }
    }

    private fun toMain() {
        val intent = Intent(this@EditProfileActivity, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun backToProfile() {
        setResult(ProtocolCode.RESULT_CODE)
        finish()
    }

    /*
    * API
    * */
    private fun apiUpdateProfile() {
        if (InternetConnection.checkConnection(this)){
            showProgressBar()
            val postRepository = Repository.create()
            postRepository.completeRequireData(bind.user?.id!!,
            SessionManager.getToken(this@EditProfileActivity)!!,
            bind.user?.nama!!, bind.user?.nik!!, bind.user?.no_telepon!!)

                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        hideProgressBar()
                        ToastNotification.show(this@EditProfileActivity, getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        hideProgressBar()
                        Log.v("RESPONSE", response.body().toString())
                        if (response.isSuccessful){
                            val user = Gson().fromJson(response.body()?.toString(), User::class.java)
                            if (user?.applicationSystem!=null){
                                if (user?.applicationSystem?.code == ResponseStatus.SUCCESS){
                                    SessionManager.setUser(user, false,this@EditProfileActivity)
                                    if (isEditProfile!!) backToProfile() else toMain()
                                } else ToastNotification.show(this@EditProfileActivity,
                                    user?.applicationSystem?.message.toString()
                                )
                            }
                        } else {  Log.e("GET_GROUP_ERR", response.message()) }
                    }
                })
        } else this@EditProfileActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun showProgressBar() { Transition.fadeIn(bind.root.loading, this) }
    private fun hideProgressBar() { Transition.fadeOut(bind.root.loading, this) }
}