package dlhk.go.idn.ui.division.admin

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.ui.monitoring.DataPengaduanListener

class ComplaintDataAdminDivisionAdapter (
    private val dataPengaduan: MutableList<ComplaintItems>,
    private val context: Context,
    private val homeListener: DataPengaduanListener
): RecyclerView.Adapter<DataPengaduanAdminDivisionHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataPengaduanAdminDivisionHolder {
        val inflater = LayoutInflater.from(parent.context)
        return DataPengaduanAdminDivisionHolder(
            inflater,
            parent
        )
    }

    override fun getItemCount(): Int {
        return dataPengaduan.size
    }

    override fun onBindViewHolder(holder: DataPengaduanAdminDivisionHolder, position: Int) {
        holder.bind(dataPengaduan[position], context)
        holder.itemView.setOnClickListener { homeListener.onItemClick(dataPengaduan[position]) }
    }
}