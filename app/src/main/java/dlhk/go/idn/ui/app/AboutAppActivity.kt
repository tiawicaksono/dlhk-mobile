package dlhk.go.idn.ui.app

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.databinding.DataBindingUtil
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.databinding.ActivityAboutAppBinding


class AboutAppActivity : BaseActivity() {
    lateinit var binding: ActivityAboutAppBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_about_app)
        init()
    }
    private fun init() {
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar, getString(R.string.title_about_app), R.color.white)
        setVersion()
    }

    private fun setVersion() {
        try {
            val versionName: String = packageManager.getPackageInfo(packageName, 0).versionName
            binding.tvVersion.text = getString(R.string.app_version, versionName)
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }

    }
}