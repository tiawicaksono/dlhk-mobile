package dlhk.go.idn.ui.complaint.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.models.DivisionData
import dlhk.go.idn.ui.complaint.DivisionListener
import dlhk.go.idn.ui.complaint.holder.DivisionHolder

class DivisionAdapter (
    private val division: MutableList<DivisionData>,
    private val context: Context,
    private val mListener: DivisionListener
): RecyclerView.Adapter<DivisionHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DivisionHolder {
        val inflater = LayoutInflater.from(parent.context)
        return DivisionHolder(
            inflater,
            parent
        )
    }

    override fun getItemCount(): Int {
        return division.size
    }

    override fun onBindViewHolder(holder: DivisionHolder, position: Int) {
        holder.bind(division[position], position, object : DivisionListener {
            override fun onItemClick(division: DivisionData, position: Int) {
                mListener.onItemClick(division, position)
            }
        })
    }
}