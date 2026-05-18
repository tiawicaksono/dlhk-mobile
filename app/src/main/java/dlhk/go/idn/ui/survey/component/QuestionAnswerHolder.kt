package dlhk.go.idn.ui.survey.component

import android.content.Context
import android.view.View
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemQuestionAnswerBinding
import dlhk.go.idn.models.QuestionSurveyAnswer

class QuestionAnswerHolder(val binding: ItemQuestionAnswerBinding,
                           val context: Context) : BaseViewHolder<QuestionSurveyAnswer>(binding.root) {
    override fun bind(item: QuestionSurveyAnswer) {

    }

    fun setData(position: Int, item: QuestionSurveyAnswer, mListener: QuestionSurveyAnswerHolderListener) {
        binding.tvAnswer.text = item.answer

        if (item.selected)
            binding.icChecked.visibility = View.VISIBLE
        else
            binding.icChecked.visibility = View.GONE

        binding.root.setOnClickListener {
            mListener.onAnswer(position, item)
        }
    }

    interface QuestionSurveyAnswerHolderListener {
        fun onAnswer(position: Int, answer: QuestionSurveyAnswer)
    }
}