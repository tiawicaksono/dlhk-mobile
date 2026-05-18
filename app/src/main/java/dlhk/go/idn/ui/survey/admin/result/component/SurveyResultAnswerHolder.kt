package dlhk.go.idn.ui.survey.admin.result.component

import android.content.Context
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemSurveyResultAnswerBinding
import dlhk.go.idn.models.QuestionSurveyAnswer

class SurveyResultAnswerHolder(val binding: ItemSurveyResultAnswerBinding, val context: Context) : BaseViewHolder<QuestionSurveyAnswer>(binding.root) {
    override fun bind(item: QuestionSurveyAnswer) {
        item.answer.let { binding.tvAnswer.text = it }
        item.total_poll.let { binding.tvGrade.text = it.toString() }
    }
}