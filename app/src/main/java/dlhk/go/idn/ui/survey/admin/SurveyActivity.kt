package dlhk.go.idn.ui.survey.admin

import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.databinding.ActivitySurveyBinding
import dlhk.go.idn.ui.survey.admin.component.AdminSurveyViewModel
import dlhk.go.idn.ui.survey.admin.component.SurveyVPAdapter

class SurveyActivity : BaseActivity(), View.OnClickListener {
    private lateinit var binding: ActivitySurveyBinding
    private lateinit var viewModel: AdminSurveyViewModel
    private lateinit var vpAdapter: SurveyVPAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_survey)
        viewModel = ViewModelProvider(this).get(AdminSurveyViewModel::class.java)
        viewModel.setActivity(this)
        init()
    }

    private fun init() {
        initToolbar()
        initListener()
        initViewPager()
        apiSurveyResult()
    }

    private fun initToolbar() {
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar,getString(R.string.title_survey), R.color.white)
    }

    private fun initListener() {
        binding.tabResult.setOnClickListener(this)
        binding.tabCriticsSuggest.setOnClickListener(this)
        binding.tabQuestion.setOnClickListener(this)
    }

    private fun initViewPager() {
        vpAdapter = SurveyVPAdapter(supportFragmentManager)
        binding.viewPager.adapter = vpAdapter
        binding.viewPager.setSwipePagingEnabled(false)
        binding.viewPager.offscreenPageLimit = 2
    }

    /**
     * OnClick
     * */

    private fun tabResultClicked() {
        binding.tabResult.setCardBackgroundColor(ContextCompat.getColor(this, R.color.button_primary))
        binding.lblResult.setTextColor(ContextCompat.getColor(this, R.color.white))
        binding.tabCriticsSuggest.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white))
        binding.lblCriticsSuggest.setTextColor(ContextCompat.getColor(this, R.color.quantum_black_100))
        binding.tabQuestion.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white))
        binding.lblQuestion.setTextColor(ContextCompat.getColor(this, R.color.quantum_black_100))
        binding.viewPager.setCurrentItem(0,true)
    }

    private fun tabCriticsSuggestClicked() {
        binding.tabResult.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white))
        binding.lblResult.setTextColor(ContextCompat.getColor(this, R.color.quantum_black_100))
        binding.tabCriticsSuggest.setCardBackgroundColor(ContextCompat.getColor(this, R.color.button_primary))
        binding.lblCriticsSuggest.setTextColor(ContextCompat.getColor(this, R.color.white))
        binding.tabQuestion.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white))
        binding.lblQuestion.setTextColor(ContextCompat.getColor(this, R.color.quantum_black_100))
        binding.viewPager.setCurrentItem(1,true)
    }

    private fun tabQuestionClicked() {
        binding.tabResult.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white))
        binding.lblResult.setTextColor(ContextCompat.getColor(this, R.color.quantum_black_100))
        binding.tabCriticsSuggest.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white))
        binding.lblCriticsSuggest.setTextColor(ContextCompat.getColor(this, R.color.quantum_black_100))
        binding.tabQuestion.setCardBackgroundColor(ContextCompat.getColor(this, R.color.button_primary))
        binding.lblQuestion.setTextColor(ContextCompat.getColor(this, R.color.white))
        binding.viewPager.setCurrentItem(2,true)
    }

    /**
     * Api
     * */

    private fun apiSurveyResult() {
        viewModel.apiSurveyResult()
    }

    override fun onClick(v: View?) {
        when (v) {
            binding.tabResult -> {
                tabResultClicked()
            }
            binding.tabCriticsSuggest -> {
                tabCriticsSuggestClicked()
            }
            binding.tabQuestion -> {
                tabQuestionClicked()
            }
        }
    }
}