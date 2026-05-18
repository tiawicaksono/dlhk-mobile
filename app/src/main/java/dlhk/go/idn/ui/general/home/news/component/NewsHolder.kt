package dlhk.go.idn.ui.general.home.news.component

import android.content.Context
import androidx.recyclerview.widget.GridLayoutManager
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ContainerItemNewsBinding
import dlhk.go.idn.models.Information
import dlhk.go.idn.ui.general.home.news.NewsAdapter

class NewsHolder(val binding: ContainerItemNewsBinding,
                 val context: Context
) : BaseViewHolder<Information>(binding.root) {
    private lateinit var newsAdapter: NewsAdapter
    override fun bind(item: Information) {

    }

    fun initRecyclerView(news: List<Information>, mListener: NewsListener) {
        newsAdapter = NewsAdapter(news, object : NewsListener{
            override fun seeAll() {

            }

            override fun onItemClick(item: Information, position: Int) {
                mListener.onItemClick(item, position)
            }

        })
        binding.btnSeeAll.setOnClickListener {
            mListener.seeAll()
        }
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = newsAdapter
        }

    }
}