package dlhk.go.idn.ui.general.profile

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.configs.SessionManager
import dlhk.go.idn.databinding.GeneralProfileFragmentBinding
import dlhk.go.idn.models.User
import dlhk.go.idn.ui.app.AboutAppActivity
import dlhk.go.idn.ui.app.ChangePasswordActivity
import dlhk.go.idn.ui.app.LoginActivity
import dlhk.go.idn.ui.app.component.ActionExitDialogFragment
import dlhk.go.idn.ui.profile.PersonalDataActivity


class GeneralProfileFragment : Fragment(), ActionExitDialogFragment.ItemClickListener {
    private lateinit var binding: GeneralProfileFragmentBinding
    private var requestType = REQ_PROFILE

    companion object {
        const val REQ_PROFILE = "P"
        const val REQ_EXIT = "E"
        fun newInstance() = GeneralProfileFragment()
    }

    private lateinit var viewModel: GeneralProfileViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(requireContext()),
            R.layout.general_profile_fragment,
            container,
            false
        )
        binding.context = this
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(GeneralProfileViewModel::class.java)
        init()
    }

    private fun init() {
        viewModel.setActivity(requireActivity())
        viewModel.configureGoogleAuth()
        observe()
        requestType = REQ_PROFILE
        viewModel.apiGetProfile()
        setVersion()
    }

    private fun setHeaderInfo() {
        SessionManager.getUser(requireActivity())?.let {
            it.nama?.let { n -> binding.tvName.text = n }
            it.email?.let { e -> binding.tvEmail.text = e }
        }
    }

    private fun observe() {
        viewModel.getLoading().observe(viewLifecycleOwner, Observer {

        })

        viewModel.getSuccess().observe(viewLifecycleOwner, Observer { response ->
            if (response.isSuccessful) {
                if (requestType == REQ_PROFILE) {
                    val user = Gson().fromJson(response.body(), User::class.java)
                    if (user.applicationSystem != null) {
                        if (ApplicationSystem.success(user.applicationSystem?.code!!)) {
                            if (user != null) {
                                SessionManager.setUser(user, false, requireActivity())
                                setHeaderInfo()
                            }
                        } else isUnauthorized(user.applicationSystem!!)
                    }
                } else {
                    val applicationSystem = Gson().fromJson(
                        response.body()?.get("applicationSystem"), ApplicationSystem::class.java
                    )
                    if (applicationSystem != null) {
                        ToastNotification.show(requireActivity(), applicationSystem.message)
                        if (ApplicationSystem.success(applicationSystem.code)) {
                            signOut()
                        }
                    }
                }
            } else {
                Log.e("GET_GROUP_ERR", response.message())
            }
        })

        viewModel.getError().observe(viewLifecycleOwner, Observer {

        })
    }

    fun toPersonalData() {
        val intent = Intent(requireContext(), PersonalDataActivity::class.java)
        requireContext().startActivity(intent)
    }

    fun toChangePassword() {
        val intent = Intent(requireContext(), ChangePasswordActivity::class.java)
        requireContext().startActivity(intent)
    }

    fun toAboutApp() {
        val intent = Intent(requireContext(), AboutAppActivity::class.java)
        requireContext().startActivity(intent)
    }

    fun toExit() {
        val actionExitDialogFragment = ActionExitDialogFragment.newInstance()
        actionExitDialogFragment.show(childFragmentManager, ActionExitDialogFragment.TAG)
    }

    override fun onExitClick() {
        requestType = REQ_EXIT
        viewModel.apiExit()
    }

    private fun isUnauthorized(applicationSystem: ApplicationSystem) {
        ToastNotification.show(requireActivity(), applicationSystem.message)
        if (applicationSystem.code == ResponseStatus.UNAUTHORIZED) {
            signOut()
        }
    }

    private fun signOut() {
        SessionManager.remove(requireActivity())
        viewModel.getFirebaseAuthAuth().signOut()
        viewModel.getGoogleSignInClient().signOut().addOnCompleteListener(requireActivity()) {
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
        }
    }

    private fun setVersion() {
        try {
            val pInfo = activity?.packageManager?.getPackageInfo(activity?.packageName.toString(), 0)?.versionName
            binding.tvVersion.text = activity?.getString(R.string.app_version, pInfo)
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }

    }

}