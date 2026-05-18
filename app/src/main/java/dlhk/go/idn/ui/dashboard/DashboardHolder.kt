package dlhk.go.idn.ui.dashboard

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.models.DataPengaduan

class DashboardHolder (inflater: LayoutInflater, parent: ViewGroup): RecyclerView.ViewHolder(inflater.inflate(R.layout.item_dashboard_menu, parent, false)) {
    private  var count : TextView? = null
    private  var title : TextView? = null
    init {
        count = itemView.findViewById(R.id.tvCounter)
        title = itemView.findViewById(R.id.tvTitle)
    }

    fun bind (menu: DashboardAdminMenu, context: Context) {
        count?.text = menu.total.toString()
        when (menu.type) {
            DataPengaduan.STATUS_TOTAL -> title?.text = context.getString(R.string.label_total_complaint)
            DataPengaduan.STATUS_NEW -> { title?.text = context.getString(R.string.label_new_complaint) }
            DataPengaduan.STATUS_AD_FORWARDED -> { title?.text = context.getString(R.string.label_new_complaint) }
            DataPengaduan.STATUS_PROGRESS -> { title?.text = context.getString(R.string.label_doing_complaint) }
            DataPengaduan.STATUS_DONE -> { title?.text = context.getString(R.string.label_done_complaint) }
            DataPengaduan.STATUS_ACCEPTED -> { title?.text = context.getString(R.string.label_accept_complaint) }
            DataPengaduan.STATUS_REJECTED -> { title?.text = context.getString(R.string.label_reject_complaint) }
        }
    }
}