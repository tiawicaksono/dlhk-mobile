package dlhk.go.idn.ui.general.home.highlight.component

import dlhk.go.idn.models.Information

interface HighlightListener {
    fun onItemClick(item: Information, position: Int)
}