package dlhk.go.idn.ui.dlhk_respon.component

import dlhk.go.idn.models.ComplaintItems

interface DLHKResponListener {
    fun onItemClick(item: ComplaintItems, position: Int)
}