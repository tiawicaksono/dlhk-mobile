package dlhk.go.idn.ui.survey.admin.result.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemSurveyResultBinding
import dlhk.go.idn.models.SurveyResult

class SurveyResultAdapter(private val data: List<SurveyResult>) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ItemSurveyResultBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_survey_result, parent, false)
        return SurveyResultHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is SurveyResultHolder -> {
                holder.initAnswers(element)
            }
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }
}