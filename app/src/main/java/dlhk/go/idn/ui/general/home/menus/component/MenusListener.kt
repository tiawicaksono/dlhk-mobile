package dlhk.go.idn.ui.general.home.menus.component

import dlhk.go.idn.models.GeneralHomeMenu

interface MenusListener {
    fun onItemClick(item: GeneralHomeMenu)
}