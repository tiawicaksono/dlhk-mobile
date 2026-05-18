package dlhk.go.idn.ui.general.notificaiton.component

import android.content.Context
import androidx.core.content.ContextCompat
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemNotificationReadBinding
import dlhk.go.idn.models.DataPengaduan
import dlhk.go.idn.models.TrackNotificationAttribute
import dlhk.go.idn.utils.DateUtils

class ItemNotificationReadHolder(val binding: ItemNotificationReadBinding,
                                 val context: Context
) : BaseViewHolder<TrackNotificationAttribute>(binding.root) {
    override fun bind(item: TrackNotificationAttribute) {
        item.progress_status?.let {
            when (item.progress_status) {
                DataPengaduan.STATUS_ACCEPTED -> {// F
                    binding.icon.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_task_accepted))
                }
                DataPengaduan.STATUS_PROGRESS -> {// P
                    binding.icon.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_task_progress))
                }
                DataPengaduan.STATUS_DONE -> {// S
                    binding.icon.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_task_done))
                }
                DataPengaduan.STATUS_REJECTED -> {// R
                    binding.icon.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_task_decline))
                }
            }

        }

        item.title?.let {
            binding.tvTitle.text = it
        }
        item.description?.let {
            binding.tvDescription.text = it
        }
        item.created_at?.let {
            binding.tvDate.text = DateUtils.durationFromNow(DateUtils.stringToDate(DateUtils.fullDateTime(it)))
        }
    }
}