package dlhk.go.idn.ui.general.notificaiton.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemNotificationReadBinding
import dlhk.go.idn.models.TrackNotificationAttribute

class ItemNotificationReadAdapter(private val data: List<TrackNotificationAttribute>,
                                  private val  mListener: ItemNotificationListener
) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ItemNotificationReadBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_notification_read, parent, false)
        return ItemNotificationReadHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is ItemNotificationReadHolder -> {
                holder.bind(element)
                holder.itemView.setOnClickListener { mListener.onItemClick(element, position) }
            }
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }
}