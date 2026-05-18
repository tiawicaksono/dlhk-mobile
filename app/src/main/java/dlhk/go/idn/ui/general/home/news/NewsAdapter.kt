package dlhk.go.idn.ui.general.home.news

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemGeneralNewsBinding
import dlhk.go.idn.models.Information
import dlhk.go.idn.ui.general.home.news.component.ItemNewsHolder
import dlhk.go.idn.ui.general.home.news.component.NewsListener

class NewsAdapter(private val data: List<Information>,
                  private val mListener: NewsListener
) : RecyclerView.Adapter<BaseViewHolder<*>>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        val binding: ItemGeneralNewsBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_general_news, parent, false)
        return ItemNewsHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = data[position]
        when(holder) {
            is ItemNewsHolder -> {
                holder.bind(element)
                holder.itemView.setOnClickListener { mListener.onItemClick(element, position) }
            }
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }
}