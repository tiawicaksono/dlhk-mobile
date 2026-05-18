package dlhk.go.idn.ui.park.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemParkBinding
import dlhk.go.idn.models.Park

class ParkListAdapter(private val data: List<Park>, private val listener: ParkListener) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ItemParkBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_park, parent, false)
        return ParkListHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is ParkListHolder -> {
                holder.bind(element)
                holder.itemView.setOnClickListener { listener.itemClicked() }
            }
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    interface ParkListener {
        fun itemClicked()
    }

}