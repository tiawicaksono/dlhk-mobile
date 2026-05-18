package dlhk.go.idn.ui.highlight.component

import android.view.View
import dlhk.go.idn.models.Highlight

interface HighlightNewsListener {
    fun onItemClick(info: Highlight)
    fun onOptionClick(view: View, info: Highlight)
}