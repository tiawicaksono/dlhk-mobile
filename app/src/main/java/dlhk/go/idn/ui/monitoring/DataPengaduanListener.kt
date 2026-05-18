package dlhk.go.idn.ui.monitoring

import dlhk.go.idn.models.ComplaintItems

interface DataPengaduanListener {
    fun onItemClick(dataPengaduan: ComplaintItems)
}