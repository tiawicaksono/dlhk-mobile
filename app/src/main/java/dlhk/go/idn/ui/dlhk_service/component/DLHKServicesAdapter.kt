package dlhk.go.idn.ui.dlhk_service.component

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemDlhkServiceBinding
import dlhk.go.idn.models.DLHKService

class DLHKServicesAdapter(
    private val isAdmin: Boolean,
    private val data: List<DLHKService>,
private val listener: DLHKServiceListener) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ItemDlhkServiceBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_dlhk_service, parent, false)
        return DLHKServiceHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is DLHKServiceHolder -> {
                if (isAdmin)
                    holder.binding.btOption.visibility = View.VISIBLE
                else
                    holder.binding.btOption.visibility = View.GONE

                holder.bind(element)
                holder.itemView.setOnClickListener {
                    listener.onItemClick(element.url)
                }
                holder.binding.btOption.setOnClickListener {
                    listener.onOptionClick(element)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    public interface DLHKServiceListener{
        fun onItemClick(url: String)
        fun onOptionClick(service: DLHKService)
    }

}