package dlhk.go.idn.ui.division

import dlhk.go.idn.models.ComplaintItems

interface DivisionListener {
    fun onItemClick(dm: ComplaintItems)
}