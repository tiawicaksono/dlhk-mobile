package dlhk.go.idn.ui.home

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class HomeAdapter (
    private val homeMenu: MutableList<HomeMenu>,
    private val context: Context,
    private val homeListener: HomeListener
): RecyclerView.Adapter<HomeHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeHolder {
        val inflater = LayoutInflater.from(parent.context)
        return HomeHolder(inflater, parent)
    }

    override fun getItemCount(): Int {
        return homeMenu.size
    }

    override fun onBindViewHolder(holder: HomeHolder, position: Int) {
        holder.bind(homeMenu[position], context)
        holder.itemView.setOnClickListener { homeListener.onItemClick(homeMenu[position]) }
    }
}