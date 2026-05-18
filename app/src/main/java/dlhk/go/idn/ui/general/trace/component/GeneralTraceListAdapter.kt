package dlhk.go.idn.ui.general.trace.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemTraceBinding
import dlhk.go.idn.models.ComplaintItems

class GeneralTraceListAdapter(private val data: List<ComplaintItems>,
                              private val mListener: TraceListener) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ItemTraceBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_trace, parent, false)
        return GeneralTraceHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is GeneralTraceHolder -> {
                holder.bind(element)
                holder.itemView.setOnClickListener { mListener.onItemClick(element, position) }
            }
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }
}