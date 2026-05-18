package dlhk.go.idn.ui.survey.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemQuestionSurveyBinding
import dlhk.go.idn.models.QuestionSurvey
import dlhk.go.idn.models.QuestionSurveyAnswer

class QuestionSurveyListAdapter(private val data: List<QuestionSurvey>,
                                private val mListener: QuestionSurveyListener) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ItemQuestionSurveyBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_question_survey, parent, false)
        return QuestionSurveyHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is QuestionSurveyHolder -> {
                holder.setData(element, position + 1, data.size, object : QuestionSurveyHolder.QuestionSurveyHolderListener{
                    override fun onAnswer(answer: QuestionSurveyAnswer) {
                        mListener.onAnswerClick(position, element, answer)
                    }
                })
            }
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    interface QuestionSurveyListener {
        fun onAnswerClick(position: Int,question: QuestionSurvey, answer: QuestionSurveyAnswer)
    }
}