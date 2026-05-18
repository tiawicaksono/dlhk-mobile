package dlhk.go.idn.ui.general.home.news.component

import dlhk.go.idn.models.Information

interface NewsListener {
    fun seeAll()
    fun onItemClick(item: Information, position: Int)
}