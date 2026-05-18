package dlhk.go.idn.ui.park.admin.component

import android.content.Context
import androidx.core.content.ContextCompat
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemParkAdminBinding
import dlhk.go.idn.models.*

class ParkListAdminHolder(val binding: ItemParkAdminBinding,
                          val context: Context) : BaseViewHolder<Park>(binding.root) {

    override fun bind(item: Park) {
        item.type.let { t ->
            t.name.let {
                binding.tvType.text = it
            }
            t.type.let {
                when (it) {
                    ParkType.TYPE_TAMAN_AKTIF -> {
                        binding.flagType.setCardBackgroundColor(ContextCompat.getColor(context, R.color.taman_aktif))
                    }
                    ParkType.TYPE_PASIF_FASUM -> {
                        binding.flagType.setCardBackgroundColor(ContextCompat.getColor(context, R.color.taman_pasif_vasum))
                    }
                    ParkType.TYPE_PASIF_MEDIAN -> {
                        binding.flagType.setCardBackgroundColor(ContextCompat.getColor(context, R.color.taman_pasif_median))
                    }
                    ParkType.TYPE_PASIF_BAHU -> {
                        binding.flagType.setCardBackgroundColor(ContextCompat.getColor(context, R.color.taman_pasif_bahu))
                    }
                    ParkType.TYPE_PASIF_PEDESTRIAN -> {
                        binding.flagType.setCardBackgroundColor(ContextCompat.getColor(context, R.color.taman_pasif_pedestrian))
                    }
                }
            }

        }
        item.name.let { binding.tvName.text = it }
        item.location.let { binding.tvAddress.text = it }
    }

    fun setOptionClick(
        listener: ParkListAdminListener
    ) {
        binding.btOption.setOnClickListener { listener.optionClick() }
    }

    interface ParkListAdminListener {
        fun optionClick()
    }
}