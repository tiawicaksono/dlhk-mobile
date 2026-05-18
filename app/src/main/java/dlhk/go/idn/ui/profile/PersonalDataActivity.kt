package dlhk.go.idn.ui.profile

import android.os.Bundle
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.configs.SessionManager
import dlhk.go.idn.databinding.ActivityPersonalDataBinding
import dlhk.go.idn.models.MUser
import dlhk.go.idn.models.User
import dlhk.go.idn.ui.profile.component.PersonalDataViewModel

class PersonalDataActivity : BaseActivity(), View.OnClickListener {
    private lateinit var binding: ActivityPersonalDataBinding
    private lateinit var viewModel: PersonalDataViewModel
    private var haveChange = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding =  DataBindingUtil.setContentView(this, R.layout.activity_personal_data)
        init()
    }

    private fun init() {
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar, getString(R.string.title_personal_data), R.color.white)
        viewModel = ViewModelProvider(this).get(PersonalDataViewModel::class.java)
        getDetail()
        observe()
        binding.btnSave.setOnClickListener(this)
    }


    private fun setPersonalData(data: MUser) {
        data.nama?.let { binding.etFullName.setText(it) }
        data.nik?.let { binding.etNik.setText(it) }
        data.no_telepon?.let { binding.etPhoneNumber.setText(it) }
        data.email?.let { binding.etEmail.setText(it) }
    }

    private fun observe() {
        viewModel.getReqDetail().observe(this, Observer {
            if (it.isSuccessful) {
                val result = Gson().fromJson(it.body().toString(), User::class.java)
                result.let { r ->
                    r?.applicationSystem.let { applicationSystem ->
                        if (applicationSystem?.code == ResponseStatus.SUCCESS){
                            SessionManager.setUser(r, false, this)
                            r.data?.user?.let { u -> setPersonalData(u) }
                        } else applicationSystem?.message?.let { m ->
                            ToastNotification.show(this, m)
                        }
                    }
                }
            }
        })

        viewModel.getReqEdit().observe(this, Observer {
            if (it.isSuccessful) {
                val result = Gson().fromJson(it.body().toString(), User::class.java)
                result.let { r ->
                    r?.applicationSystem.let { applicationSystem ->
                        if (applicationSystem?.code == ResponseStatus.SUCCESS){
                            getDetail()
                        } else applicationSystem?.message?.let { m ->
                            ToastNotification.show(this, m)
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

    private fun edit() {
        if (binding.etFullName.text.toString().isNotEmpty()){
            if (binding.etNik.text.toString().isNotEmpty()){
                if (binding.etPhoneNumber.text.toString().isNotEmpty()){
                    if (binding.etEmail.text.toString().isNotEmpty()){
                        SessionManager.getUser(this)?.id?.let {
                            viewModel.apiUpdateProfile(this,
                                it,
                                binding.etFullName.text.toString(),
                                binding.etNik.text.toString(),
                                binding.etPhoneNumber.text.toString(),
                                binding.etEmail.text.toString())
                        }
                    } else ToastNotification.show(this,"Nama lengkap harus diisi")
                } else ToastNotification.show(this,"Nomor Handphone harus diisi")
            } else ToastNotification.show(this,"NIK lengkap harus diisi")
        } else ToastNotification.show(this,"Nama lengkap harus diisi")
    }

    private fun getDetail() {
        SessionManager.getUser(this)?.id?.let {
            viewModel.apiGetDetail(this, it)
        }
    }

    override fun onClick(p0: View?) {
        if (p0 == binding.btnSave) {
            edit()
        }
    }
}