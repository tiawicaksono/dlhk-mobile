package dlhk.go.idn.ui.highlight.component

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import dlhk.go.idn.R
import dlhk.go.idn.configs.ApplicationConfig
import dlhk.go.idn.models.Highlight

class HighlightNewsHolder (inflater: LayoutInflater, parent: ViewGroup): RecyclerView.ViewHolder(inflater.inflate(R.layout.item_highlight_admin, parent, false)) {
    private  var item : CardView? = null
    private  var image : ImageView? = null
    private var btOption: ImageButton? = null

    init {
        item = itemView.findViewById(R.id.item)
        image = itemView.findViewById(R.id.image)
        btOption = itemView.findViewById(R.id.btOption)
    }

    fun bind (info : Highlight, highlightListener: HighlightNewsListener) {
        info.let { info ->
            info.media.let {
                if (it.size > 0) {
                    image?.visibility = View.VISIBLE
                    Picasso.get().load(ApplicationConfig.BASE_MEDIA_URL + ApplicationConfig.MEDIA_NEWS + it[0].nama)
                        .placeholder(R.drawable.placeholder_img).fit().centerCrop().into(image)
                } else image?.visibility = View.GONE
            }
            btOption?.setOnClickListener { highlightListener.onOptionClick(it, info) }
        }
    }
}