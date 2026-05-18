package dlhk.go.idn.ui.registration

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import dlhk.go.idn.R
import kotlinx.android.synthetic.main.activity_registration_success.*

class RegistrationSuccessActivity : AppCompatActivity() {
    var email = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration_success)
        email = intent.getStringExtra("email").toString()
        message.text = getString(R.string.message_registration_success, email)
        buttonToLogin.setOnClickListener {
            finish()
        }
    }
}