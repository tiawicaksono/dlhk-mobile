package dlhk.go.idn.ui.general.home.news.component

import android.content.Context
import com.squareup.picasso.Picasso
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.configs.ApplicationConfig
import dlhk.go.idn.databinding.ItemGeneralNewsBinding
import dlhk.go.idn.models.Information

class ItemNewsHolder(val binding: ItemGeneralNewsBinding,
                     val context: Context
) : BaseViewHolder<Information>(binding.root) {
    override fun bind(item: Information) {
        item.media.let {
            if (it.size > 0) {
                Picasso.get().load(ApplicationConfig.BASE_MEDIA_URL + ApplicationConfig.MEDIA_NEWS + it[0].nama)
                    .placeholder(R.drawable.placeholder_img).fit().centerCrop().into(binding.image)
            }
        }

        item.judul.let {
            binding.tvTopic.text = it
        }

        item.deskripsi.let {
            if (it.length > 29) {
                binding.tvDescription.text = it.subSequence(0,28)
                binding.tvDescription.append(" ...")
            } else binding.tvDescription.text = it
        }
    }
}