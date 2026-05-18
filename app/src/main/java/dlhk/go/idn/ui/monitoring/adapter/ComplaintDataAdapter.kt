package dlhk.go.idn.ui.monitoring.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.ui.monitoring.DataPengaduanListener
import dlhk.go.idn.ui.monitoring.holder.DataPengaduanHolder

class ComplaintDataAdapter (
    private val dataPengaduan: MutableList<ComplaintItems>,
    private val context: Context,
    private val homeListener: DataPengaduanListener
): RecyclerView.Adapter<DataPengaduanHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataPengaduanHolder {
        val inflater = LayoutInflater.from(parent.context)
        return DataPengaduanHolder(
            inflater,
            parent
        )
    }

    override fun getItemCount(): Int {
        return dataPengaduan.size
    }

    override fun onBindViewHolder(holder: DataPengaduanHolder, position: Int) {
        dataPengaduan[position].let { holder.bind(dataPengaduan[position], context) }
        holder.itemView.setOnClickListener { homeListener.onItemClick(dataPengaduan[position]) }
    }
}