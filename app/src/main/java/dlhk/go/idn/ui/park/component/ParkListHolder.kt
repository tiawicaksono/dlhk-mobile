package dlhk.go.idn.ui.park.component

import android.content.Context
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemParkBinding
import dlhk.go.idn.models.*

class ParkListHolder(val binding: ItemParkBinding,
                     val context: Context) : BaseViewHolder<Park>(binding.root) {

    override fun bind(item: Park) {
        item.name.let { binding.tvName.text = it }
        item.location.let { binding.tvAddress.text = it }
    }
}