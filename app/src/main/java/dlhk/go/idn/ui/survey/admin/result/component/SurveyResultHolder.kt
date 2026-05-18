package dlhk.go.idn.ui.survey.admin.result.component

import android.content.Context
import androidx.recyclerview.widget.LinearLayoutManager
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemSurveyResultBinding
import dlhk.go.idn.models.SurveyResult

class SurveyResultHolder(val binding: ItemSurveyResultBinding, val context: Context) : BaseViewHolder<SurveyResult>(binding.root) {
    private lateinit var surveyResultAnswerAdapter: SurveyResultAnswerAdapter
    override fun bind(item: SurveyResult) {
    }

    fun initAnswers(item: SurveyResult) {
        item.question.let { binding.tvQuestion.text = it }
        surveyResultAnswerAdapter = SurveyResultAnswerAdapter(item.answers)
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = surveyResultAnswerAdapter
        }
    }
}