package dlhk.go.idn.ui.app.user

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.models.MUser
import dlhk.go.idn.utils.Constants

class ManagementUserHolder (inflater: LayoutInflater, parent: ViewGroup): RecyclerView.ViewHolder(inflater.inflate(R.layout.item_users, parent, false)) {
    private  var tvEmail : TextView? = null
    private  var tvRole : TextView? = null
    init {
        tvEmail = itemView.findViewById(R.id.tvEmail)
        tvRole = itemView.findViewById(R.id.tvRole)
    }

    fun bind (user: MUser, context: Context) {
        tvEmail?.text = user.email
        when (user?.role) {
            Constants.SUPER_ADMIN -> { tvRole?.text = context.getString(R.string.role_super_admin) }
            Constants.ADMIN -> { tvRole?.text = context.getString(R.string.role_admin) }
            Constants.SUB_DIVISION -> { tvRole?.text = context.getString(R.string.role_division) }
            Constants.APPLICANT -> { tvRole?.text = context.getString(R.string.role_people) }
        }
    }
}