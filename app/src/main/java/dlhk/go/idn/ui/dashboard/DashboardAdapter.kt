package dlhk.go.idn.ui.dashboard

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class DashboardAdapter (
    private val menu: MutableList<DashboardAdminMenu>,
    private val context: Context,
    private val homeListener: DashboardListener
): RecyclerView.Adapter<DashboardHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DashboardHolder {
        val inflater = LayoutInflater.from(parent.context)
        return DashboardHolder(inflater, parent)
    }

    override fun getItemCount(): Int {
        return menu.size
    }

    override fun onBindViewHolder(holder: DashboardHolder, position: Int) {
        holder.bind(menu[position], context)
        holder.itemView.setOnClickListener { homeListener.onItemClick(menu[position]) }
    }
}