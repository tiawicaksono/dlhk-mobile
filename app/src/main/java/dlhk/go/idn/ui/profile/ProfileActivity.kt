package dlhk.go.idn.ui.profile

import android.content.Intent
import android.os.Bundle
import androidx.databinding.DataBindingUtil
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.databinding.ActivityProfileBinding
import dlhk.go.idn.configs.ProtocolCode
import dlhk.go.idn.configs.SessionManager

class ProfileActivity : BaseActivity() {
    private lateinit var bind: ActivityProfileBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = DataBindingUtil.setContentView(this, R.layout.activity_profile)
        bind.user = MUser
        bind.activity = this

        supportActionBar?.title = getString(R.string.nav_profile)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
    }

    fun editProfile(){
        val intent = Intent(this, EditProfileActivity::class.java)
        intent.putExtra("title", getString(R.string.title_edit_profile))
        intent.putExtra("isEditProfile", true)
        startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == ProtocolCode.RESULT_CODE){
            if (requestCode == ProtocolCode.REQUEST_CODE){
                bind.user = SessionManager.getUser(this@ProfileActivity)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}