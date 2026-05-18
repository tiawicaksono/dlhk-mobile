package dlhk.go.idn.ui.survey.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemQuestionAnswerBinding
import dlhk.go.idn.models.QuestionSurveyAnswer

class QuestionSurveyAnswerAdapter(private val data: List<QuestionSurveyAnswer>,
                                  private val mListener: QuestionSurveyAnswerListener) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ItemQuestionAnswerBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_question_answer, parent, false)
        return QuestionAnswerHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is QuestionAnswerHolder -> {
                holder.setData(position, element, object : QuestionAnswerHolder.QuestionSurveyAnswerHolderListener{
                    override fun onAnswer(position: Int, answer: QuestionSurveyAnswer) {
                        mListener.onAnswerClick(position, answer)
                    }
                })
            }
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    interface QuestionSurveyAnswerListener {
        fun onAnswerClick(position: Int, answer: QuestionSurveyAnswer)
    }
}