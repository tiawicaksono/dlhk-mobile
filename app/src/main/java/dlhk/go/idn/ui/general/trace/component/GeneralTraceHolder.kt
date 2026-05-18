package dlhk.go.idn.ui.general.trace.component

import android.content.Context
import androidx.core.content.ContextCompat
import com.squareup.picasso.Picasso
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.configs.ApplicationConfig
import dlhk.go.idn.databinding.ItemTraceBinding
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.models.DataPengaduan
import dlhk.go.idn.utils.DateUtils
import dlhk.go.idn.utils.MediaUtils

class GeneralTraceHolder(val binding: ItemTraceBinding, val context: Context) : BaseViewHolder<ComplaintItems>(binding.root) {
    override fun bind(item: ComplaintItems) {
        item.media.let {
            if (it.size > 0){
                it[0].extension.let { m ->
                    if (MediaUtils.isImage(m)) {
                        it[0].nama.let { name ->
                            Picasso.get().load(ApplicationConfig.BASE_MEDIA_URL + name)
                                .placeholder(R.drawable.placeholder_img).fit().centerCrop().into(binding.image)
                        }
                    } else if (MediaUtils.isVideo(m)) {
                        binding.image.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.bg_play_video))
                    }
                }
            } else binding.image.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.placeholder_img))
        }

        if (item.pengaduan.length > 50) {
            binding.tvTitle.text = item.pengaduan.substring(0, 40) + "..."
        } else {
            binding.tvTitle.text = item.pengaduan
        }

        binding.tvName.text = item.user?.nama
        binding.tvAddress.text = item.alamat

        item.created_at.let {
            binding.tvDate.text = DateUtils.fullDateTime(item.created_at)
        }

        item.status.let {
            when (item.status) {
                DataPengaduan.STATUS_NEW -> {
                    binding.statusContainer.setCardBackgroundColor(ContextCompat.getColor(context, R.color.reported))
                    binding.tvStatus.text = "Dilaporkan"
                }
                DataPengaduan.STATUS_PROGRESS -> {
                    binding.statusContainer.setCardBackgroundColor(ContextCompat.getColor(context, R.color.doing))
                    binding.tvStatus.text = "Sedang diperbaiki"
                }
                DataPengaduan.STATUS_DONE -> {
                    binding.statusContainer.setCardBackgroundColor(ContextCompat.getColor(context, R.color.done))
                    binding.tvStatus.text = "Selesai"
                }
                DataPengaduan.STATUS_ACCEPTED, DataPengaduan.STATUS_AD_FORWARDED -> {
                    binding.statusContainer.setCardBackgroundColor(ContextCompat.getColor(context, R.color.hitam))
                    binding.tvStatus.text = context.getString(R.string.accepted)
                }
                DataPengaduan.STATUS_REJECTED -> {
                    binding.statusContainer.setCardBackgroundColor(ContextCompat.getColor(context, R.color.rejected))
                    binding.tvStatus.text = context.getString(R.string.label_rejected)
                }
            }
        }
    }
}