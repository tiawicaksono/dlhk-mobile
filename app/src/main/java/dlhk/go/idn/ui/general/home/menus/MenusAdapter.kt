package dlhk.go.idn.ui.general.home.menus

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemGeneralHomeMenuBinding
import dlhk.go.idn.models.GeneralHomeMenu
import dlhk.go.idn.ui.general.home.menus.component.ItemMenuHolder
import dlhk.go.idn.ui.general.home.menus.component.MenusListener

class MenusAdapter(private val data: List<GeneralHomeMenu>,
                   private val mListener: MenusListener
) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ItemGeneralHomeMenuBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_general_home_menu, parent, false)
        return ItemMenuHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is ItemMenuHolder -> {
                holder.bind(element)
                holder.itemView.setOnClickListener { mListener.onItemClick(element) }
            }
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }
}