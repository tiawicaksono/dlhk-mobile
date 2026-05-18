package dlhk.go.idn.ui.app.user

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.models.MUser

class ManagementUserAdapter(
    private val users: MutableList<MUser>,
    private val context: Context,
    private val mListener: ManagementUserListener
) : RecyclerView.Adapter<ManagementUserHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ManagementUserHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ManagementUserHolder(inflater, parent)
    }

    override fun getItemCount(): Int {
        return users.size
    }

    override fun onBindViewHolder(holder: ManagementUserHolder, position: Int) {
        holder.bind(users[position], context)
        holder.itemView.setOnClickListener { mListener.onClick(users[position]) }
    }
}