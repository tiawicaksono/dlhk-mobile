package dlhk.go.idn.ui.app

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import dlhk.go.idn.R
import dlhk.go.idn.utils.ValidationUtils

class ForgotPasswordActivity : AppCompatActivity(), View.OnClickListener {
    lateinit var buttonNext: CardView
    lateinit var etEmail: EditText
    lateinit var etCode: EditText
    lateinit var llEmail: LinearLayout
    lateinit var llCode: LinearLayout
    private var step: Int? = 1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)
        supportActionBar?.title = "Lupa kata Sandi"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        setView()
    }
    private fun setView() {
        llEmail = findViewById(R.id.llEmail)
        llCode = findViewById(R.id.llCode)
        etEmail = findViewById(R.id.etEmail)
        etCode = findViewById(R.id.etCode)
        buttonNext = findViewById(R.id.buttonNext)
        buttonNext.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        if (p0 == buttonNext) {
            if (step == 1) validationStep1()
            else if (step == 2) validationStep2()
        }
    }

    private fun validationStep1() {
        if (etEmail.text.toString().isNotEmpty()){
            if (ValidationUtils.isValidEmail(etEmail.text.toString())){
                apiGetRecoveryCode()
            } else etEmail.error = getString(R.string.message_email_not_valid)
        } else  etEmail.error = getString(R.string.message_email_is_empty)
    }

    private fun validationStep2() {
        if (etCode.text.toString().isNotEmpty()){

        } else  etCode.error = getString(R.string.message_recovery_code)
    }

    override fun onSupportNavigateUp(): Boolean {
        if (step == 1)
        onBackPressed()
        else if (step == 2) {
            step = 1
            llEmail.visibility = View.VISIBLE
            llCode.visibility = View.GONE
        }
        return true
    }

    /*
    * API
    * */

    private fun apiGetRecoveryCode() {
        step = 2
        llEmail.visibility = View.GONE
        llCode.visibility = View.VISIBLE
    }

    private fun apiResetPassword() {
        finish()
    }
}