package dlhk.go.idn.ui.app

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.configs.SessionManager
import dlhk.go.idn.databinding.ActivityChangePasswordBinding
import dlhk.go.idn.helpers.InfoDialogFragment
import dlhk.go.idn.models.User
import dlhk.go.idn.ui.app.component.ActionExitDialogFragment
import dlhk.go.idn.ui.app.component.ChangePasswordViewModel

class ChangePasswordActivity : BaseActivity(), View.OnClickListener, InfoDialogFragment.ItemClickListener {
    private lateinit var binding: ActivityChangePasswordBinding
    private lateinit var viewModel: ChangePasswordViewModel
    private var haveChange = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding =  DataBindingUtil.setContentView(this, R.layout.activity_change_password)
        init()
    }

    private fun init() {
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar, getString(R.string.title_change_password), R.color.white)
        viewModel = ViewModelProvider(this).get(ChangePasswordViewModel::class.java)
        viewModel.setActivity(this)
        viewModel.configureGoogleAuth()
        etListener()
        observe()
        binding.btnSave.setOnClickListener(this)
    }

    private fun observe() {

        viewModel.getReqEdit().observe(this, Observer {
            if (it.isSuccessful) {
                val result = Gson().fromJson(it.body().toString(), User::class.java)
                result.let { r ->
                    r?.applicationSystem.let { applicationSystem ->
                        if (applicationSystem?.code == ResponseStatus.SUCCESS){
                            val infoDialogFragment = InfoDialogFragment.newInstance("Berhasil","Berhasil mengubah kata sandi, silakan login kembali")
                            infoDialogFragment.isCancelable = false
                            infoDialogFragment.show(supportFragmentManager, ActionExitDialogFragment.TAG)
                        }
                    }
                }
            }
        })

        viewModel.getLoading().observe(this, Observer {
            if (it) binding.progressBar.visibility = View.VISIBLE
            else binding.progressBar.visibility = View.GONE
        })
    }

    private fun setButtonSave() {
        if (binding.etOldPassword.text.isNotEmpty() &&
            binding.etNewPassword.text.isNotEmpty() &&
            binding.etRetypeNewPassword.text.isNotEmpty() ) {
                binding.btnSave.isEnabled = true
                binding.btnSave.setBackgroundColor(ContextCompat.getColor(this, R.color.button_primary))
        } else {
            binding.btnSave.isEnabled = false
            binding.btnSave.setBackgroundColor(ContextCompat.getColor(this, R.color.grey_light_900))
        }
    }

    private fun etListener() {
        binding.etOldPassword.addTextChangedListener(object : TextWatcher{
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) { }
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) { setButtonSave() }
            override fun afterTextChanged(p0: Editable?) { }
        })

        binding.etNewPassword.addTextChangedListener(object : TextWatcher{
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) { }
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) { setButtonSave() }
            override fun afterTextChanged(p0: Editable?) { }
        })

        binding.etRetypeNewPassword.addTextChangedListener(object : TextWatcher{
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) { }
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) { setButtonSave() }
            override fun afterTextChanged(p0: Editable?) { }
        })
    }

    private fun changePassword() {
        if (binding.etNewPassword.text.toString() == binding.etRetypeNewPassword.text.toString()){
            SessionManager.getUser(this)?.id?.let {
                viewModel.apiChangePassword(this,
                    it,
                    binding.etNewPassword.text.toString(),
                    binding.etOldPassword.text.toString())
            }
        } else {
            binding.etRetypeNewPassword.error = getString(R.string.msg_password_not_match)
            ToastNotification.show(this,getString(R.string.msg_password_not_match))
        }
    }

    private fun exit() {
        SessionManager.remove(this)
        viewModel.getFirebaseAuthAuth().signOut()
        viewModel.getGoogleSignInClient().signOut().addOnCompleteListener(this) {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
        }
    }
    override fun onClick(p0: View?) {
        if (p0 == binding.btnSave) {
            changePassword()
        }
    }

    override fun onOkClick() {
        exit()
    }
}