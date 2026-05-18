package dlhk.go.idn.ui.dlhk_service.component

import android.content.Context
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemDlhkServiceBinding
import dlhk.go.idn.models.*

class DLHKServiceHolder(val binding: ItemDlhkServiceBinding,
                        val context: Context) : BaseViewHolder<DLHKService>(binding.root) {
    override fun bind(item: DLHKService) {
        binding.tvName.text = item.name
    }

}