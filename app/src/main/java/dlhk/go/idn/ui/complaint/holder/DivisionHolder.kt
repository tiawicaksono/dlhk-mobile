package dlhk.go.idn.ui.complaint.holder

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.models.DivisionData
import dlhk.go.idn.ui.complaint.DivisionListener

class DivisionHolder (inflater: LayoutInflater, parent: ViewGroup): RecyclerView.ViewHolder(inflater.inflate(R.layout.item_choose_division, parent, false)) {
    private  var item : CheckBox? = null
    init {
        item = itemView.findViewById(R.id.checkbox)
    }

    fun bind (division: DivisionData, position: Int, mListener: DivisionListener) {
        item?.isChecked = division.checked
        item?.text = division.name
        item?.setOnClickListener { mListener.onItemClick(division, position) }
    }
}