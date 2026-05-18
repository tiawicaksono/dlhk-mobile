package dlhk.go.idn.ui.gallery.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.models.Galeri
import dlhk.go.idn.ui.gallery.GalleryListener

class GaleriAdapter (
    private val galeri: MutableList<Galeri>,
    private val context: Context,
    private val galleryListener: GalleryListener
): RecyclerView.Adapter<GaleriHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GaleriHolder {
        val inflater = LayoutInflater.from(parent.context)
        return GaleriHolder(inflater, parent)
    }

    override fun getItemCount(): Int {
        return galeri.size
    }

    override fun onBindViewHolder(holder: GaleriHolder, position: Int) {
        holder.bind(galeri[position], context)
        holder.itemView.setOnClickListener { galleryListener.onItemClick(galeri[position]) }
        holder.itemView.setOnLongClickListener {
            galleryListener.onDelete(galeri[position])
            true}
    }
}