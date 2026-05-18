package dlhk.go.idn.ui.general.home.highlight

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ContainerItemHighlightBinding
import dlhk.go.idn.models.Information
import dlhk.go.idn.ui.general.home.highlight.component.HighlightHolder
import dlhk.go.idn.ui.general.home.highlight.component.HighlightListener

class HighlightAdapter(private val data: List<Information>,
                       private val mListener: HighlightListener
) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ContainerItemHighlightBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.container_item_highlight, parent, false)
        return HighlightHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is HighlightHolder -> {
                holder.bind(element)
                holder.itemView.setOnClickListener { mListener.onItemClick(element, position) }
            }
        }
    }

    override fun getItemCount(): Int {
        return 1
    }
}