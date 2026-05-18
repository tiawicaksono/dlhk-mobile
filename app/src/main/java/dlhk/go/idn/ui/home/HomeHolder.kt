package dlhk.go.idn.ui.home

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R

class HomeHolder (inflater: LayoutInflater, parent: ViewGroup): RecyclerView.ViewHolder(inflater.inflate(R.layout.item_home_menu, parent, false)) {
    private  var button : CardView? = null
    private  var icon : ImageView? = null
    private  var label : TextView? = null
    init {
        button = itemView.findViewById(R.id.button)
        icon = itemView.findViewById(R.id.icon)
        label = itemView.findViewById(R.id.label)
    }

    fun bind (homeMenu: HomeMenu, context: Context) {
        icon?.setImageDrawable(ContextCompat.getDrawable(context, homeMenu.icon))
        label?.text = homeMenu.labelMenu
        button?.setCardBackgroundColor(ContextCompat.getColor(context, homeMenu.bgColor))
    }
}