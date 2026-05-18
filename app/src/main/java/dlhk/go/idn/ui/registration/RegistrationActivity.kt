package dlhk.go.idn.ui.registration

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.utils.ValidationUtils
import kotlinx.android.synthetic.main.loading.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegistrationActivity : AppCompatActivity() {
    lateinit var etEmail: EditText
    lateinit var etPhoneNumber: EditText
    lateinit var etNIK: EditText
    lateinit var etName: EditText
    lateinit var btnRegister: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)
        supportActionBar?.title = getString(R.string.title_register)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        setView()
    }

    private fun setView() {
        etEmail = findViewById(R.id.etEmail)
        etPhoneNumber = findViewById(R.id.etPhoneNumber)
        etNIK = findViewById(R.id.etNIK)
        etName = findViewById(R.id.etName)
        btnRegister = findViewById(R.id.buttonRegister)
        actionButton()
    }

    private fun actionButton() {
        btnRegister.setOnClickListener {
            if (etEmail.text.isNotEmpty()){
                if (ValidationUtils.isValidEmail(etEmail.text.toString())) {
                    if (etName.text.isNotEmpty()){
                        if (etPhoneNumber.text.isNotEmpty()){
                            if (etNIK.text.isNotEmpty()){
                                if (ValidationUtils.isValidLengthNik(etNIK.text.toString())) {
                                    apiRegister()
                                } else etNIK.error = getString(R.string.message_validation_length_nik)
                            } else etNIK.error = getString(R.string.message_nik_is_empty)
                        } else etPhoneNumber.error = getString(R.string.message_phone_number_is_empty)
                    } else etName.error = getString(R.string.message_password_is_empty)
                } else etEmail.error = getString(R.string.message_email_not_valid)
            } else etEmail.error = getString(R.string.message_email_is_empty)
        }
    }

    /*
    * Api
    * */
    private fun apiRegister() {
        if (InternetConnection.checkConnection(this@RegistrationActivity)){
            showProgressBar()
            val postRepository = Repository.create()
            postRepository.register(
                etEmail.text.toString(),
                etPhoneNumber.text.toString(),
                etNIK.text.toString(),
                etName.text.toString()
            )
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) { onFailure(t) }
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        onResponse(response)
                    }
                })
        } else this@RegistrationActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun onFailure(t: Throwable) {
        Log.v("ERROR", t.message!!)
        hideProgressBar()
        ToastNotification.show(this@RegistrationActivity, getString(R.string.terjadi_kesalahan_coba_lagi))
    }
    private fun onResponse(response: Response<JsonObject>) {
        hideProgressBar()
        if (response.isSuccessful){
            val applicationSystem = Gson().fromJson(response.body()?.get("applicationSystem"), ApplicationSystem::class.java)
            if (applicationSystem!=null){
                ToastNotification.show(this@RegistrationActivity, applicationSystem.message)
                if (applicationSystem.code == ResponseStatus.SUCCESS){
                    val intent = Intent(this, RegistrationSuccessActivity::class.java)
                    intent.putExtra("email", etEmail.text.toString())
                    startActivity(intent)
                    finish()
                }
            }
        } else {  Log.e("GET_GROUP_ERR", response.message()) }
    }
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun showProgressBar() { Transition.fadeIn(loading, this) }
    private fun hideProgressBar() { Transition.fadeOut(loading, this) }
}