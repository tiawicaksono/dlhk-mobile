package dlhk.go.idn.ui.survey

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.core.view.isInvisible
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.databinding.ActivitySurveyFillingBinding
import dlhk.go.idn.models.*
import dlhk.go.idn.ui.survey.component.SurveySuccessDialog
import dlhk.go.idn.ui.survey.component.QuestionSurveyListAdapter
import dlhk.go.idn.ui.survey.component.SurveyGuideDialogFragment
import dlhk.go.idn.ui.survey.component.SurveyViewModel


class SurveyFillingActivity : BaseActivity(), View.OnClickListener {
    private lateinit var binding: ActivitySurveyFillingBinding
    private lateinit var viewModel: SurveyViewModel
    private lateinit var questionSurveyListAdapter: QuestionSurveyListAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_survey_filling)
        viewModel = ViewModelProvider(this).get(SurveyViewModel::class.java)
        viewModel.setActivity(this)
        init()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val inflater = menuInflater
        inflater.inflate(R.menu.menu_info, menu)
        return true

    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        println("BACK ID : "+ item.itemId)
        when (item.itemId) {
            R.id.action_info -> infoClicked()
            else -> {
                onBackPressed()
            }
        }

        return true

    }

    private fun init() {
        initToolbar()
        initRecyclerView()
        initListener()
        setObserve()
        apiSurveyQuestion()
    }

    private fun initToolbar() {
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar, getString(R.string.title_dlhk_survey), R.color.white)
    }

    private fun initRecyclerView() {
        questionSurveyListAdapter = QuestionSurveyListAdapter(viewModel.getQuestions(), object : QuestionSurveyListAdapter.QuestionSurveyListener{
            override fun onAnswerClick(positon: Int, question: QuestionSurvey, answer: QuestionSurveyAnswer) {
                binding.containerBottom.visibility = View.VISIBLE
                viewModel.setQuestionPosition(positon)
                apiSubmit(question.code, answer.code)
            }
        })
        binding.recyclerView.apply {
            layoutManager = object : LinearLayoutManager(context, RecyclerView.HORIZONTAL, false) {
                override fun canScrollHorizontally(): Boolean {
                    return false
                }
            }
            adapter = questionSurveyListAdapter
        }
    }

    private fun initEnterCriticsSuggest() {
        binding.containerBottom.visibility = View.VISIBLE
        binding.recyclerView.visibility = View.GONE
        binding.containerCriticsSuggest.visibility = View.VISIBLE
        binding.btnNext.visibility = View.GONE
        binding.btnDone.isInvisible = true
        binding.btnDone.visibility = View.VISIBLE
    }

    private fun initListener() {

        binding.btnNext.setOnClickListener(this)
        binding.btnDone.setOnClickListener(this)

    }

    private fun showSuccessDialog() {
        val dialog = SurveySuccessDialog()
        dialog.isCancelable = false
        dialog.setListener(object : SurveySuccessDialog.SurveyListener{
            override fun onOk() {
                println("MASUK OK")
                finish()
            }
        })
        dialog.show(supportFragmentManager, "success_dialog")
    }

    /*
    * OnCLick
    * */

    private fun infoClicked() {
        val dialogSurveyGuideBinding = SurveyGuideDialogFragment.newInstance()
        dialogSurveyGuideBinding.show(supportFragmentManager, SurveyGuideDialogFragment.TAG)
    }

    private fun nextClicked() {
        binding.containerBottom.visibility = View.GONE
        if (viewModel.getQuestionPosition() == viewModel.getQuestions().size -1) {
            initEnterCriticsSuggest()
        } else {
            binding.recyclerView.scrollToPosition(viewModel.getQuestionPosition() + 1)
        }
    }

    private fun doneClicked() {
        apiSubmitCriticsSuggest(binding.etCriticsSuggest.text.toString())
    }

    override fun onClick(p0: View?) {
        when (p0) {
            binding.btnNext -> {
                nextClicked()
            }
            binding.btnDone -> {
                doneClicked()
            }
        }
    }

    /*
    * Api
    * */

    private fun setObserve() {
        viewModel.getQuestionSurvey().observe(this, Observer {
            if (it.isSuccessful) {
                val result = Gson().fromJson(it.body().toString(), QuestionSurveyList::class.java)
                result.let { list ->
                    list?.applicationSystem.let { applicationSystem ->
                        if (applicationSystem?.code == ResponseStatus.SUCCESS){
                            list?.data?.attribute?.let { a ->
                                viewModel.getQuestions().addAll(a as MutableList<QuestionSurvey>)
                                questionSurveyListAdapter.notifyDataSetChanged()
                            }
                        } else applicationSystem?.message?.let { msg ->
                            ToastNotification.show(this, msg)
                        }
                    }
                }
            }
        })

        viewModel.getSubmitCriticsSuggest().observe(this, Observer {
            if (it.isSuccessful) {
                val result = Gson().fromJson(it.body().toString(), QuestionSurveyList::class.java)
                result.let { list ->
                    list?.applicationSystem.let { applicationSystem ->
                        if (applicationSystem?.code == ResponseStatus.SUCCESS){
                            showSuccessDialog()
                        }
                    }
                }
            }
        })

        viewModel.getLoading().observe(this, Observer {
            if (it) binding.progressBar.visibility = View.VISIBLE
            else binding.progressBar.visibility = View.GONE
        })

        viewModel.getError().observe(this, Observer {

        })
    }

    private fun apiSurveyQuestion() {
        viewModel.apiSurveyQuestion()
    }

    private fun apiSubmit(questionCode: Int, answerCode: Int) {
        viewModel.apiSubmit(questionCode, answerCode)
    }

    private fun apiSubmitCriticsSuggest(description: String) {
        viewModel.apiSubmitCriticsSuggest(description)
    }


}