package dlhk.go.idn.ui.survey.admin.critics_suggest.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemCriticsSuggestBinding
import dlhk.go.idn.models.CriticsSuggest

class CriticsSuggestAdapter(private val data: List<CriticsSuggest>) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ItemCriticsSuggestBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_critics_suggest, parent, false)
        return CriticsSuggestHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is CriticsSuggestHolder -> {
                holder.bind(element)
            }
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }
}