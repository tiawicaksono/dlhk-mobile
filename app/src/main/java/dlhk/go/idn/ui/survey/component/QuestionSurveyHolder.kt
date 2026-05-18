package dlhk.go.idn.ui.survey.component

import android.content.Context
import androidx.recyclerview.widget.LinearLayoutManager
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemQuestionSurveyBinding
import dlhk.go.idn.models.QuestionSurvey
import dlhk.go.idn.models.QuestionSurveyAnswer

class QuestionSurveyHolder(val binding: ItemQuestionSurveyBinding,
                           val context: Context) : BaseViewHolder<QuestionSurvey>(binding.root) {
    private lateinit var questionSurveyAnswerAdapter: QuestionSurveyAnswerAdapter
    override fun bind(item: QuestionSurvey) {

    }

    fun setData(item: QuestionSurvey, number: Int, size: Int, mListener: QuestionSurveyHolderListener) {
        binding.tvQuestionNumber.text = "Pertanyaan $number dari $size"
        binding.tvQuestion.text = item.question
        initRecyclerView(item.answers, mListener)
    }

    private fun initRecyclerView(items: List<QuestionSurveyAnswer>, mListener: QuestionSurveyHolderListener) {
        questionSurveyAnswerAdapter = QuestionSurveyAnswerAdapter(items, object : QuestionSurveyAnswerAdapter.QuestionSurveyAnswerListener{
            override fun onAnswerClick(position: Int, answer: QuestionSurveyAnswer) {
                items[position].selected = true
                items.forEachIndexed { index, _ ->
                    items[index].selected = index == position
                }
                questionSurveyAnswerAdapter.notifyDataSetChanged()
                mListener.onAnswer(answer)
            }
        })

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = questionSurveyAnswerAdapter
        }
    }

    interface QuestionSurveyHolderListener {
        fun onAnswer(answer: QuestionSurveyAnswer)
    }
}