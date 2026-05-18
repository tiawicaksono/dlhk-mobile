package dlhk.go.idn.ui.general.notificaiton.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.*
import dlhk.go.idn.models.*

class GeneralNotificationAdapter(
                                 private val dataSet: List<GeneralNotification>,
                                 private val mListener: GeneralNotificationListener) :
    RecyclerView.Adapter<BaseViewHolder<*>>() {
    companion object {
        private const val TYPE_UNREAD = 0
        private const val TYPE_READ = 1
    }


    override fun getItemViewType(position: Int): Int {
        return when (dataSet[position].type) {
            GeneralNotification.TYPE_UNREAD -> TYPE_UNREAD
            GeneralNotification.TYPE_READ -> TYPE_READ
            else -> throw IllegalArgumentException("Invalid type of data $position")
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        return when (viewType) {
            TYPE_UNREAD -> {
                val binding: ContainerNotificationBinding = DataBindingUtil.inflate(
                    LayoutInflater.from(parent.context),
                    R.layout.container_notification, parent, false)
                NotificationUnReadHolder(binding, parent.context) }
            TYPE_READ -> {
                val binding: ContainerNotificationBinding = DataBindingUtil.inflate(
                    LayoutInflater.from(parent.context),
                    R.layout.container_notification, parent, false)
                NotificationReadHolder(binding, parent.context) }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun getItemCount(): Int {
        return dataSet.size
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = dataSet[position]
        when(holder) {
            is NotificationUnReadHolder -> {
                holder.initRecyclerView(element.unRead, object : ItemNotificationListener{
                    override fun onItemClick(item: TrackNotificationAttribute, position: Int) {
                        mListener.onItemClick(item, position)
                    }

                    override fun onItemClick(item: TrackNotificationAttribute) {
                        mListener.onItemClick(item, -1)
                    }

                })
            }
            is NotificationReadHolder -> {
                holder.initRecyclerView(element.read, object : ItemNotificationListener{
                    override fun onItemClick(item: TrackNotificationAttribute, position: Int) {
                        mListener.onItemClick(item, position)
                    }

                    override fun onItemClick(item: TrackNotificationAttribute) {
                        mListener.onItemClick(item, -1)
                    }

                })
            }

        }
    }

}