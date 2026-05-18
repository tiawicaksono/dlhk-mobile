package dlhk.go.idn.ui.survey.admin.result.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemSurveyResultAnswerBinding
import dlhk.go.idn.models.QuestionSurveyAnswer

class SurveyResultAnswerAdapter(private val data: List<QuestionSurveyAnswer>) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ItemSurveyResultAnswerBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_survey_result_answer, parent, false)
        return SurveyResultAnswerHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is SurveyResultAnswerHolder -> {
                holder.bind(element)
            }
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }
}