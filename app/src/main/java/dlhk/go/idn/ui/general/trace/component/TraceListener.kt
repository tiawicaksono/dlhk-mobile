package dlhk.go.idn.ui.general.trace.component

import dlhk.go.idn.models.ComplaintItems

interface TraceListener {
    fun onItemClick(item: ComplaintItems, position: Int)
}