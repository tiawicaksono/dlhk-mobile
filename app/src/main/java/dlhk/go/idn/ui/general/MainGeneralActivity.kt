package dlhk.go.idn.ui.general

import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.configs.ProtocolCode
import dlhk.go.idn.databinding.ActivityMainGeneralBinding
import dlhk.go.idn.ui.app.component.ActionExitDialogFragment
import dlhk.go.idn.ui.complaint.CreateComplaintActivity
import dlhk.go.idn.ui.general.component.MainGeneralVPAdapter
import dlhk.go.idn.ui.general.component.MainGeneralViewModel
import dlhk.go.idn.ui.general.home.GeneralHomeFragment
import dlhk.go.idn.ui.general.notificaiton.GeneralNotificationFragment
import dlhk.go.idn.ui.general.profile.GeneralProfileFragment
import dlhk.go.idn.ui.general.trace.GeneralTraceFragment

class MainGeneralActivity : BaseActivity(), ActionExitDialogFragment.ItemClickListener {
    private lateinit var binding: ActivityMainGeneralBinding
    private val viewModel: MainGeneralViewModel by viewModels()
    private var canBack: Boolean = false
    private var vpIndex: Int = 0
    private lateinit var generalVPAdapter: MainGeneralVPAdapter
    private lateinit var generalHomeFragment: GeneralHomeFragment
    private lateinit var generalTraceFragment: GeneralTraceFragment
    private lateinit var generalNotificationFragment: GeneralNotificationFragment
    private lateinit var generalProfileFragment: GeneralProfileFragment
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main_general)
        binding.activity = this
        binding.viewModel = viewModel
        init()
    }

    private fun init() {
        changeStatusBar(binding.root, R.color.bg_toolbar)
        viewModel.setActivity(this)
        viewModel.setHomeActive(true)
        initViewPager()
        observe()
    }

    private fun initViewPager() {
        generalVPAdapter = MainGeneralVPAdapter(supportFragmentManager)
        binding.viewPager.adapter = generalVPAdapter
        binding.viewPager.setSwipePagingEnabled(false)
        binding.viewPager.offscreenPageLimit = 3
    }

    private fun setToolbar(appBarBg: Int, icon: Int, titleColor: Int, title: Int, icVisibility: Boolean = true) {
        binding.appBar.setBackgroundColor(ContextCompat.getColor(this, appBarBg))
        binding.icAppBar.setImageDrawable(ContextCompat.getDrawable(this, icon))
        binding.toolbarTitle.setTextColor(ContextCompat.getColor(this, titleColor))
        binding.toolbarTitle.text = getString(title)
        if (icVisibility) binding.icAppBar.visibility = View.VISIBLE
        else binding.icAppBar.visibility = View.GONE
    }

    private fun observe() {
        viewModel.homeClicked.observe(this, Observer<Boolean> {
            generalHomeFragment = generalVPAdapter.getGeneralHomeFragment()
            changeStatusBar(binding.root, R.color.bg_toolbar)
            setToolbar(R.color.bg_toolbar, R.drawable.ic_logo_home, R.color.white, R.string.dlhk_sidoarjo, true)
            binding.toolbarTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12F)
            binding.toolbarLine.visibility = View.GONE
            canBack = false
            vpIndex = 0
            binding.viewPager.setCurrentItem(vpIndex,true)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavHome),  R.drawable.ic_home_active)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavTrace),  R.drawable.ic_nav_trace)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavNotification),  R.drawable.ic_nav_notification)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavProfile),  R.drawable.ic_nav_profile)
            viewModel.setLabelNavigationColor(arrayOf(binding.lblNavHome),  R.color.nav_active)
            viewModel.setLabelNavigationColor(arrayOf(binding.lblNavProfile, binding.lblNavTrace, binding.lblNavNotificaiton), R.color.nav_inactive)
        })
        viewModel.traceClicked.observe(this, Observer<Boolean> {
            generalTraceFragment = generalVPAdapter.getGeneralTraceFragment()
            changeStatusBar(binding.root, R.color.white)
            binding.icAppBar.visibility = View.GONE
            setToolbar(R.color.white, R.drawable.ic_back, R.color.dark_900, R.string.nav_trace, false)
            binding.toolbarTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20F)
            binding.toolbarLine.visibility = View.VISIBLE
            canBack = true
            vpIndex = 1
            binding.viewPager.setCurrentItem(vpIndex,true)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavTrace),  R.drawable.ic_nav_trace_active)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavHome),  R.drawable.ic_home)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavNotification),  R.drawable.ic_nav_notification)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavProfile),  R.drawable.ic_nav_profile)
            viewModel.setLabelNavigationColor(arrayOf(binding.lblNavTrace),  R.color.nav_active)
            viewModel.setLabelNavigationColor(arrayOf(binding.lblNavHome, binding.lblNavProfile, binding.lblNavNotificaiton), R.color.nav_inactive)
        })
        viewModel.createReportClicked.observe(this, Observer<Boolean> {
            val intent = Intent(this, CreateComplaintActivity::class.java)
            startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
        })
        viewModel.notificationClicked.observe(this, Observer<Boolean> {
            generalNotificationFragment = generalVPAdapter.getGeneralNotificationFragment()
            changeStatusBar(binding.root, R.color.white)
            setToolbar(R.color.white, R.drawable.ic_back, R.color.dark_900, R.string.nav_notification, false)
            binding.toolbarTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20F)
            binding.toolbarLine.visibility = View.VISIBLE
            canBack = true
            vpIndex = 2
            binding.viewPager.setCurrentItem(vpIndex,true)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavNotification),  R.drawable.ic_nav_notification_active)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavTrace),  R.drawable.ic_nav_trace)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavHome),  R.drawable.ic_home)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavProfile),  R.drawable.ic_nav_profile)
            viewModel.setLabelNavigationColor(arrayOf(binding.lblNavNotificaiton),  R.color.nav_active)
            viewModel.setLabelNavigationColor(arrayOf(binding.lblNavHome, binding.lblNavTrace, binding.lblNavProfile), R.color.nav_inactive)
        })
        viewModel.profileClicked.observe(this, Observer<Boolean> {
            generalProfileFragment = generalVPAdapter.getGeneralProfileFragment()
            changeStatusBar(binding.root, R.color.white)
            setToolbar(R.color.white, R.drawable.ic_back, R.color.dark_900, R.string.nav_profile, false)
            binding.toolbarTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20F)
            binding.toolbarLine.visibility = View.VISIBLE
            canBack = true
            vpIndex = 3
            binding.viewPager.setCurrentItem(vpIndex,true)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavProfile),  R.drawable.ic_nav_profile_active)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavTrace),  R.drawable.ic_nav_trace)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavNotification),  R.drawable.ic_nav_notification)
            viewModel.changeNavigationIcon(arrayOf(binding.icNavHome),  R.drawable.ic_home)
            viewModel.setLabelNavigationColor(arrayOf(binding.lblNavProfile),  R.color.nav_active)
            viewModel.setLabelNavigationColor(arrayOf(binding.lblNavHome, binding.lblNavTrace, binding.lblNavNotificaiton), R.color.nav_inactive)
        })
    }

    fun trackClick() {
        viewModel.setTraceActive(true)
    }

    fun backClick() {
        if (canBack) {
            viewModel.homeClicked.postValue(true)
        }
    }

    override fun onExitClick() {
        generalProfileFragment.onExitClick()
    }

}