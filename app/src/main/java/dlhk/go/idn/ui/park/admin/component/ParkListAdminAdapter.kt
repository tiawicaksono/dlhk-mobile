package dlhk.go.idn.ui.park.admin.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemParkAdminBinding
import dlhk.go.idn.models.Park

class ParkListAdminAdapter(private val data: List<Park>, private val listener: ParkListener) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ItemParkAdminBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_park_admin, parent, false)
        return ParkListAdminHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is ParkListAdminHolder -> {
                holder.bind(element)
                holder.itemView.setOnClickListener { listener.itemClicked() }
                holder.setOptionClick(object : ParkListAdminHolder.ParkListAdminListener {
                    override fun optionClick() {
                        listener.optionClicked(element)
                    }

                })
            }
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    interface ParkListener {
        fun itemClicked()
        fun optionClicked(park: Park)
    }

}