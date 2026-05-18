package dlhk.go.idn.ui.division.admin

import android.app.Activity
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import dlhk.go.idn.R
import dlhk.go.idn.configs.ApplicationConfig
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.models.DataPengaduan
import dlhk.go.idn.utils.DateUtils
import dlhk.go.idn.utils.FontUtils
import dlhk.go.idn.utils.MediaUtils

class DataPengaduanAdminDivisionHolder (inflater: LayoutInflater, parent: ViewGroup): RecyclerView.ViewHolder(inflater.inflate(R.layout.item_pengaduan, parent, false)) {
    private  var item : CardView? = null
    private  var image : ImageView? = null
    private  var title : TextView? = null
    private  var tiket : TextView? = null
    private  var tanggal : TextView? = null
    private  var namaPengaju : TextView? = null
    private  var status : TextView? = null
    init {
        item = itemView.findViewById(R.id.item)
        image = itemView.findViewById(R.id.imageNoResult)
        title = itemView.findViewById(R.id.tv_title)
        tiket = itemView.findViewById(R.id.tiket)
        tanggal = itemView.findViewById(R.id.tanggalPengajuan)
        namaPengaju = itemView.findViewById(R.id.namaPengaju)
        status = itemView.findViewById(R.id.status)
    }

    fun bind (dataPengaduan: ComplaintItems, context: Context) {

        dataPengaduan.media.let {
            if (it.size > 0){
                it[0].extension.let { m ->
                    if (MediaUtils.isImage(m)) {
                        it[0].nama.let { name ->
                            Picasso.get().load(ApplicationConfig.BASE_MEDIA_URL + name)
                                .placeholder(R.drawable.placeholder_img).fit().centerCrop().into(image)
                        }
                    } else if (MediaUtils.isVideo(m)) {
                        image?.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.bg_play_video))
                    }
                }
            } else image?.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.placeholder_img))
        }

        dataPengaduan.pengaduan.let { title?.text = it }

        tiket?.typeface = FontUtils.fontInterBold(context as Activity)
        tiket?.text = context.getString(R.string.tiket)
        tiket?.append(" : ")
        tiket?.append(dataPengaduan.id)

        tanggal?.typeface = FontUtils.fontInterReguler(context)
        tanggal?.text = context.getString(R.string.diajukan_pada)
        tanggal?.append(" ")
        dataPengaduan.created_at.let {
            tanggal?.append(DateUtils.fullDateTime(dataPengaduan.created_at))
        }

        namaPengaju?.typeface = FontUtils.fontInterMedium(context)
        namaPengaju?.text = context.getString(R.string.oleh)
        namaPengaju?.append(" : ")
        dataPengaduan.user.let {
            dataPengaduan.user?.nama?.let { namaPengaju?.append(dataPengaduan.user!!.nama) }
        } ?: namaPengaju?.append("-")

        status?.typeface = FontUtils.fontInterBold(context)
        dataPengaduan.status.let {
            when (dataPengaduan.status) {
                DataPengaduan.STATUS_AD_FORWARDED -> {
                    status?.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary))
                    status?.text = context.getString(R.string.baru)
                }
                DataPengaduan.STATUS_ACCEPTED -> {
                    status?.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary))
                    status?.text = context.getString(R.string.lbl_received_by_coordinator)
                }
                DataPengaduan.STATUS_PROGRESS -> {
                    status?.setTextColor(ContextCompat.getColor(context, R.color.quantum_googred))
                    status?.text = context.getString(R.string.sedang_diperbaiki)
                }
                DataPengaduan.STATUS_DONE -> {
                    status?.setTextColor(ContextCompat.getColor(context, R.color.quantum_googgreen))
                    status?.text = context.getString(R.string.selesai_diperbaiki)
                }
            }
        }
    }
}