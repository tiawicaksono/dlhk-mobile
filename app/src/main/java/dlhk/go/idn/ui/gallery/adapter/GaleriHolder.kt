package dlhk.go.idn.ui.gallery.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import dlhk.go.idn.R
import dlhk.go.idn.configs.ApplicationConfig
import dlhk.go.idn.models.Galeri

class GaleriHolder (inflater: LayoutInflater, parent: ViewGroup): RecyclerView.ViewHolder(inflater.inflate(R.layout.item_galeri, parent, false)) {
    private  var image : ImageView? = null
    init {
        image = itemView.findViewById(R.id.imageNoResult)
    }

    fun bind (gallery: Galeri, context: Context) {
        gallery.let { g ->
            g.media.let {
                if (it.size > 0) {
                    Picasso.get().load(ApplicationConfig.BASE_MEDIA_URL+ it[0].nama)
                        .placeholder(R.drawable.placeholder_img).fit().centerCrop().into(image)
                }
            }
        }
    }
}