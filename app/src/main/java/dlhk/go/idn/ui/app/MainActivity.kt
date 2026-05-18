package dlhk.go.idn.ui.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.view.GravityCompat
import androidx.databinding.DataBindingUtil
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.Observer
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.navigation.NavigationView
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.ActivityMainBinding
import dlhk.go.idn.models.User
import dlhk.go.idn.ui.app.component.MainViewModel
import dlhk.go.idn.ui.app.user.ManagementUserActivity
import dlhk.go.idn.ui.dlhk_service.DLHKServiceActivity
import dlhk.go.idn.ui.gallery.GalleryActivity
import dlhk.go.idn.ui.highlight.HighlightNewsActivity
import dlhk.go.idn.ui.information.InformationActivity
import dlhk.go.idn.ui.park.admin.ParkListAdminActivity
import dlhk.go.idn.ui.profile.EditProfileActivity
import dlhk.go.idn.ui.profile.ProfileActivity
import dlhk.go.idn.ui.survey.admin.SurveyActivity
import dlhk.go.idn.utils.Constants

class MainActivity : BaseActivity(), NavigationView.OnNavigationItemSelectedListener {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var navHeader: View
    private lateinit var name: TextView
    private lateinit var division: TextView
    private lateinit var navController: NavController
    private var doubleBackToExitPressedOnce = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        init()
    }

    private fun init() {
        val toolbar: Toolbar = findViewById(R.id.toolbar)

        setSupportActionBar(toolbar)
        initView()
        getFCMToken()
        apiProfile()
        setupPermission()
        checkCompleteData()
        setNavigationMenu()
        setVersion()
        observe()
    }

    private fun initView() {
        drawerLayout = findViewById(R.id.drawer_layout)
        navView = findViewById(R.id.nav_view)
        navHeader = navView.getHeaderView(0)
        name = navHeader.findViewById(R.id.tvName)
        division = navHeader.findViewById(R.id.tvDivision)

        navController = findNavController(R.id.nav_host_fragment)
        appBarConfiguration = AppBarConfiguration(setOf(
            R.id.nav_dashboard, R.id.nav_home, R.id.nav_division, R.id.nav_management_user, R.id.nav_info, R.id.nav_highlight, R.id.nav_park, R.id.nav_logout ), drawerLayout)

        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)
        navView.setNavigationItemSelectedListener(this)
    }

    private fun setVersion() {
        try {
            val pInfo = packageManager?.getPackageInfo(packageName, 0)?.versionName
            binding.tvVersion.text = getString(R.string.app_version, pInfo)
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        drawerLayout.closeDrawer(GravityCompat.START)
        when (item.itemId) {
            R.id.nav_dashboard -> { navController.navigate(R.id.nav_dashboard) }
            R.id.nav_home -> { navController.navigate(R.id.nav_home) }
            R.id.nav_division -> { navController.navigate(R.id.nav_division) }
            R.id.nav_logout -> { apiLogout() }
            R.id.nav_profile -> { toProfile() }
            R.id.nav_management_user -> { toManagementUser() }
            R.id.nav_info -> { toInformation() }
            R.id.nav_highlight -> {toHighlightNews()}
            R.id.nav_park -> {toPark()}
            R.id.nav_gallery -> {toGallery()}
            R.id.nav_survey -> {toSurvey()}
            R.id.nav_service -> {toService()}
        }
        return true
    }

    private fun setNavigationMenu() {
        MUser?.nama.let { name.text = it }

        MUser?.role.let {
            when(MUser?.role) {
                Constants.SUPER_ADMIN -> {
                    division.text = getString(R.string.role_super_admin)
                    navController.navigate(R.id.nav_dashboard)
                    showHideNavMenu(arrayOf(R.id.nav_dashboard, R.id.nav_management_user, R.id.nav_info, R.id.nav_highlight, R.id.nav_park, R.id.nav_gallery, R.id.nav_service), true)
                    showHideNavMenu(arrayOf(R.id.nav_home, R.id.nav_division, R.id.nav_survey), false)
                }
                Constants.ADMIN -> {
                    division.text = getString(R.string.role_admin)
                    navController.navigate(R.id.nav_dashboard)
                    showHideNavMenu(arrayOf(R.id.nav_dashboard, R.id.nav_info, R.id.nav_highlight, R.id.nav_park, R.id.nav_gallery, R.id.nav_service), true)
                    showHideNavMenu(arrayOf(R.id.nav_home, R.id.nav_management_user, R.id.nav_division, R.id.nav_survey), false)
                }
                Constants.ADMIN_DIVISION  -> {
                    division.text = getString(R.string.role_admin_division)
                    navController.navigate(R.id.nav_dashboard)
                    showHideNavMenu(arrayOf(R.id.nav_dashboard), true)
                    showHideNavMenu(arrayOf(R.id.nav_home, R.id.nav_management_user, R.id.nav_division, R.id.nav_info, R.id.nav_highlight, R.id.nav_park, R.id.nav_gallery, R.id.nav_survey, R.id.nav_service), false)
                }
                Constants.SUB_DIVISION -> {
                    division.text = getString(R.string.role_division)
                    navController.navigate(R.id.nav_division)
                    showHideNavMenu(arrayOf(R.id.nav_division), true)
                    showHideNavMenu(arrayOf(R.id.nav_dashboard, R.id.nav_home, R.id.nav_management_user, R.id.nav_info, R.id.nav_highlight, R.id.nav_park, R.id.nav_gallery, R.id.nav_survey, R.id.nav_service), false)
                }
                Constants.APPLICANT -> {
                    showHideNavMenu(arrayOf(R.id.nav_home), true)
                    showHideNavMenu(arrayOf(R.id.nav_dashboard, R.id.nav_division, R.id.nav_management_user, R.id.nav_info, R.id.nav_highlight, R.id.nav_park, R.id.nav_gallery, R.id.nav_survey, R.id.nav_service), false)
                }
            }
        }
    }

    private fun showHideNavMenu(ids: Array<Int>, show: Boolean) {
        for (i in ids) { navView.menu.findItem(i).isVisible = show }
    }

    private fun checkCompleteData() {
        if (MUser?.nama.isNullOrEmpty() || MUser?.nik.isNullOrEmpty() || MUser?.no_telepon.isNullOrEmpty()) {
            val intent = Intent(this, EditProfileActivity::class.java)
            intent.putExtra("title", getString(R.string.title_complite_personal_data))
            startActivity(intent)
            finish()
        }
    }

    private fun toProfile () {
        val intent = Intent(this, ProfileActivity::class.java)
        startActivity(intent)
    }

    private fun toManagementUser () {
        val intent = Intent(this, ManagementUserActivity::class.java)
        startActivity(intent)
    }

    private fun toInformation() {
        val intent = Intent(this, InformationActivity::class.java)
        startActivity(intent)
    }

    private fun toHighlightNews() {
        val intent = Intent(this, HighlightNewsActivity::class.java)
        startActivity(intent)
    }

    private fun toPark() {
        val intent = Intent(this, ParkListAdminActivity::class.java)
        startActivity(intent)
    }

    private fun toGallery() {
        val intent = Intent(this, GalleryActivity::class.java)
        startActivity(intent)
    }

    private fun toSurvey() {
        val intent = Intent(this, SurveyActivity::class.java)
        startActivity(intent)
    }

    private fun toService() {
        val intent = Intent(this, DLHKServiceActivity::class.java)
        startActivity(intent)
    }

    private fun setupPermission () {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.CAMERA
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
            if (!Permission.hasPermissions(this, permissions.toString())) {
                ActivityCompat.requestPermissions(this, permissions, ProtocolCode.PERMISSION_STORAGE_CODE)
            }
        }
    }

    override fun onBackPressed() {
        if (doubleBackToExitPressedOnce) {
            apiLogout()
            return
        }
        doubleBackToExitPressedOnce = true
        ToastNotification.show(this@MainActivity, getString(R.string.message_press_again_to_quit))
        Handler().postDelayed({ doubleBackToExitPressedOnce = false }, 2000)
    }

    /*
    * API REQUEST
    * */

    private fun observe() {
        viewModel.getProfile().observe(this, Observer {
            val user = Gson().fromJson(it.body(), User::class.java)
            user?.let{ us ->
                us.applicationSystem?.code?.let { code ->
                    if (ApplicationSystem.success(code)){
                        SessionManager.setUser(us, false, this@MainActivity)
                    } else {
                        us.applicationSystem?.let { u -> isUnauthorized(u) }
                    }
                }
            }
        })

        viewModel.getLogout().observe(this, Observer {
            val applicationSystem = Gson().fromJson(it.body()?.get("applicationSystem"), ApplicationSystem::class.java)
            applicationSystem?.let { aps ->
                ToastNotification.show(this@MainActivity, aps.message)
                if (ApplicationSystem.success(aps.code)){ signOut() }
            }
        })

        viewModel.getError().observe(this, Observer {
            Log.e(this.localClassName, "ERROR API REQUEST")
        })
    }

    private fun apiProfile(){
        viewModel.apiProfile(this@MainActivity)
    }

    private fun apiLogout(){
        viewModel.apiLogout(this@MainActivity)
    }

}