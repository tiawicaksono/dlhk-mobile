package dlhk.go.idn.ui.general.home.highlight.component

import android.content.Context
import android.view.View
import com.squareup.picasso.Picasso
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.configs.ApplicationConfig
import dlhk.go.idn.databinding.ItemHighlightBinding
import dlhk.go.idn.models.Information

class ItemHighlightHolder(val binding: ItemHighlightBinding, val context: Context) : BaseViewHolder<Information>(binding.root) {
    override fun bind(item: Information) {
        item.media.let {
            if (it.size > 0) {
                Picasso.get().load(ApplicationConfig.BASE_MEDIA_URL + ApplicationConfig.MEDIA_NEWS + it[0].nama)
                    .placeholder(R.drawable.placeholder_img).fit().centerCrop().into(binding.image)
            }
        }
    }
    fun setSpaceStart(position: Int, length: Int) {

        if (position == 0) {
            binding.spaceStart.visibility = View.VISIBLE
        } else {
            binding.spaceStart.visibility = View.GONE
        }

        if (position == length - 1) {
            binding.spaceEnd.visibility = View.VISIBLE
        } else {
            binding.spaceEnd.visibility = View.GONE
        }
    }

}