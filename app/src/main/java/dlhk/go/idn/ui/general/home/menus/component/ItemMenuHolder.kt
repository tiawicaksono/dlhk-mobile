package dlhk.go.idn.ui.general.home.menus.component

import android.content.Context
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemGeneralHomeMenuBinding
import dlhk.go.idn.models.GeneralHomeMenu

class ItemMenuHolder(val binding: ItemGeneralHomeMenuBinding,
                     val context: Context
) : BaseViewHolder<GeneralHomeMenu>(binding.root) {
    override fun bind(item: GeneralHomeMenu) {
        binding.icon.setImageDrawable(item.icon)
        binding.label.text = item.name
    }
}