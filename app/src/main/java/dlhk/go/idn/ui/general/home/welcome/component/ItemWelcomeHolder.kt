package dlhk.go.idn.ui.general.home.welcome.component

import android.content.Context
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ContainerItemWelcomeBinding
import dlhk.go.idn.models.MUser
import java.util.*


class ItemWelcomeHolder(
    val binding: ContainerItemWelcomeBinding,
    val context: Context
) : BaseViewHolder<MUser>(binding.root) {
    override fun bind(item: MUser) {
        val c: Calendar = Calendar.getInstance()
        when (c.get(Calendar.HOUR_OF_DAY)) {
            in 0..11 -> {
                binding.tvWelcome.text = context.getString(R.string.good_morning, item.nama)
            }
            in 12..13 -> {
                binding.tvWelcome.text = context.getString(R.string.good_lunch, item.nama)
            }
            in 15..17 -> {
                binding.tvWelcome.text = context.getString(R.string.good_afternoon, item.nama)
            }
            in 19..23 -> {
                binding.tvWelcome.text = context.getString(R.string.good_night, item.nama)
            } else -> {
                binding.tvWelcome.text = context.getString(R.string.say_hello, item.nama)
            }
        }
    }

}