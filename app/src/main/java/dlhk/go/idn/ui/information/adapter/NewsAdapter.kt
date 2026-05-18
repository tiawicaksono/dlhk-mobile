package dlhk.go.idn.ui.information.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.models.Information
import dlhk.go.idn.ui.information.InformationListener
import dlhk.go.idn.ui.information.holder.InformationHolder

class NewsAdapter (
    private val info: MutableList<Information>,
    private val editMode: Boolean? = false,
    private val informationListener: InformationListener
): RecyclerView.Adapter<InformationHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InformationHolder {
        val inflater = LayoutInflater.from(parent.context)
        return InformationHolder(inflater, parent)
    }

    override fun getItemCount(): Int {
        return info.size
    }

    override fun onBindViewHolder(holder: InformationHolder, position: Int) {
        editMode?.let {
            holder.bind(info[position], object : InformationListener{
                override fun onItemClick(information: Information) {

                }

                override fun onOptionClick(view: View, info: Information) {
                    informationListener.onOptionClick(view, info)
                }
            }, it)
        }
        holder.itemView.setOnClickListener { informationListener.onItemClick(info[position]) }
    }
}