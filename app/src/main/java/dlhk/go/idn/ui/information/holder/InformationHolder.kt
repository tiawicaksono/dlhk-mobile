package dlhk.go.idn.ui.information.holder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import dlhk.go.idn.R
import dlhk.go.idn.configs.ApplicationConfig
import dlhk.go.idn.models.Information
import dlhk.go.idn.ui.information.InformationListener
import dlhk.go.idn.utils.DateUtils

class InformationHolder (inflater: LayoutInflater, parent: ViewGroup): RecyclerView.ViewHolder(inflater.inflate(R.layout.item_informasi, parent, false)) {
    private  var item : CardView? = null
    private  var image : ImageView? = null
    private  var judul : TextView? = null
    private  var deskripsi : TextView? = null
    private var tvTanggal: TextView? = null
    private var btOption: ImageButton? = null

    init {
        item = itemView.findViewById(R.id.item)
        image = itemView.findViewById(R.id.imageNoResult)
        judul = itemView.findViewById(R.id.tvJudul)
        deskripsi = itemView.findViewById(R.id.tvDeskripsi)
        tvTanggal = itemView.findViewById(R.id.tvTanggal)
        btOption = itemView.findViewById(R.id.btOption)
    }

    fun bind (info : Information, informationListener: InformationListener, editMode: Boolean) {
        info.let { info ->
            info.media.let {
                if (it.size > 0) {
                    image?.visibility = View.VISIBLE
                    Picasso.get().load(ApplicationConfig.BASE_MEDIA_URL + ApplicationConfig.MEDIA_NEWS + it[0].nama)
                        .placeholder(R.drawable.placeholder_img).fit().centerCrop().into(image)
                } else image?.visibility = View.GONE
            }
            info.judul.let { judul?.text = it }
            info.deskripsi.let{ deskripsi?.text = it }
            info.updated_at.let{ tvTanggal?.text = DateUtils.fullDateTime(it) }
            if (editMode) btOption?.visibility = View.VISIBLE
            else btOption?.visibility = View.GONE
            btOption?.setOnClickListener { informationListener.onOptionClick(it, info) }
        }
    }
}