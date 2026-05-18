package dlhk.go.idn.ui.general.home.highlight.component

import android.content.Context
import androidx.recyclerview.widget.LinearLayoutManager
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ContainerItemHighlightBinding
import dlhk.go.idn.models.Information
import dlhk.go.idn.ui.general.home.highlight.ItemHighlightAdapter

class HighlightHolder(val binding: ContainerItemHighlightBinding,
                      val context: Context
) : BaseViewHolder<Information>(binding.root) {
    private lateinit var itemHighlightAdapter: ItemHighlightAdapter
    override fun bind(item: Information) {

    }

    fun initRecyclerView(highlights: List<Information>, mListener: HighlightListener) {
        itemHighlightAdapter = ItemHighlightAdapter(highlights, object : HighlightListener{
            override fun onItemClick(item: Information, position: Int) {
                mListener.onItemClick(item, position)
            }

        })
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = itemHighlightAdapter
        }

        binding.indicator.attachToRecyclerView(binding.recyclerView)
    }
}