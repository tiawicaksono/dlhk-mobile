package dlhk.go.idn.ui.general.home.component

import dlhk.go.idn.models.GeneralHomeMenu
import dlhk.go.idn.models.Information

interface GeneralHomeListener {
    fun onItemHighlightClick(item: Information, position: Int)
    fun onMenuCLick(item: GeneralHomeMenu)
    fun onSeeAllNewsClick()
    fun onItemNewsClick(item: Information, position: Int)
}