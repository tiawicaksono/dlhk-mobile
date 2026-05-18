package dlhk.go.idn.ui.information

import android.view.View
import dlhk.go.idn.models.Information

interface InformationListener {
    fun onItemClick(info: Information)
    fun onOptionClick(view: View, info: Information)
}