package dlhk.go.idn.ui.survey

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.databinding.DataBindingUtil
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.configs.ApplicationConfig
import dlhk.go.idn.databinding.ActivityWelcomeSurveyBinding

class WelcomeSurveyActivity : BaseActivity() {
    private lateinit var binding: ActivityWelcomeSurveyBinding
    var openSurveyApps = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_welcome_survey)
        init()
    }

    private fun init() {
        initToolbar()
        initListener()
    }

    private fun initToolbar() {
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar, getString(R.string.title_dlhk_survey), R.color.white)
    }

    private fun initListener() {
        binding.btnYes.setOnClickListener {
            val intent = Intent(this, SurveyFillingActivity::class.java)
            startActivity(intent)
            finish()
        }
        binding.btnSurveyApps.setOnClickListener {
            openSurveyApps = true
            binding.containerChooseSurvey.visibility = View.GONE
        }
        binding.btnSurveySkm.setOnClickListener {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(ApplicationConfig.SURVEY_SKM_URL))
            startActivity(browserIntent)
        }
    }

    override fun onBackPressed() {
        if (openSurveyApps) {
            openSurveyApps = false;
            binding.containerChooseSurvey.visibility = View.VISIBLE
        } else
            finish()
    }
}