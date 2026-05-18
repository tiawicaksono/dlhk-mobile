package dlhk.go.idn.ui.general.notificaiton.component

import android.content.Context
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ContainerNotificationBinding
import dlhk.go.idn.models.Information
import dlhk.go.idn.models.TrackNotificationAttribute

class NotificationUnReadHolder(val binding: ContainerNotificationBinding,
                               val context: Context
) : BaseViewHolder<Information>(binding.root) {
    private lateinit var unReadAdapter: ItemNotificationUnReadAdapter
    override fun bind(item: Information) {

    }

    fun initRecyclerView(data: List<TrackNotificationAttribute>, mListener: ItemNotificationListener) {
        binding.textView.text = context.getString(R.string.lbl_notification_unread)
        if (data.isNotEmpty()) binding.lblEmpty.visibility = View.GONE
        else binding.lblEmpty.visibility = View.VISIBLE
        unReadAdapter = ItemNotificationUnReadAdapter(data, object : ItemNotificationListener {
            override fun onItemClick(item: TrackNotificationAttribute, position: Int) {
                mListener.onItemClick(item, position)
            }

            override fun onItemClick(item: TrackNotificationAttribute) {
                mListener.onItemClick(item)
            }

        })
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = unReadAdapter
        }

    }
}