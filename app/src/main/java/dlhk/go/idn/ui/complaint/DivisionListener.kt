package dlhk.go.idn.ui.complaint

import dlhk.go.idn.models.DivisionData

interface DivisionListener {
    fun onItemClick(division: DivisionData, position: Int)
}