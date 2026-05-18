package dlhk.go.idn.ui.highlight.component

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.models.Highlight

class HighlightNewsAdapter (
    private val info: MutableList<Highlight>,
    private val highlightListener: HighlightNewsListener
): RecyclerView.Adapter<HighlightNewsHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HighlightNewsHolder {
        val inflater = LayoutInflater.from(parent.context)
        return HighlightNewsHolder(inflater, parent)
    }

    override fun getItemCount(): Int {
        return info.size
    }

    override fun onBindViewHolder(holder: HighlightNewsHolder, position: Int) {
        holder.bind(info[position], object : HighlightNewsListener{
            override fun onItemClick(info: Highlight) {
                highlightListener.onItemClick(info)
            }

            override fun onOptionClick(view: View, info: Highlight) {
                highlightListener.onOptionClick(view, info)
            }
        })
        holder.itemView.setOnClickListener { highlightListener.onItemClick(info[position]) }
    }
}