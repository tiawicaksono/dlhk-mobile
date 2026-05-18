package dlhk.go.idn.ui.general.notificaiton

import android.content.Intent
import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ProtocolCode
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.databinding.GeneralNotificationFragmentBinding
import dlhk.go.idn.models.*
import dlhk.go.idn.ui.complaint.ComplaintDetailActivity
import dlhk.go.idn.ui.general.notificaiton.component.GeneralNotificationAdapter
import dlhk.go.idn.ui.general.notificaiton.component.GeneralNotificationListener
import dlhk.go.idn.ui.general.notificaiton.component.GeneralNotificationViewModel
import kotlinx.android.synthetic.main.complaint_done_detail_popup.*

class GeneralNotificationFragment : Fragment() {

    companion object {
        fun newInstance() = GeneralNotificationFragment()
    }

    private lateinit var binding: GeneralNotificationFragmentBinding
    private lateinit var viewModel: GeneralNotificationViewModel
    private lateinit var gnAdapter: GeneralNotificationAdapter
    private var notifications: MutableList<GeneralNotification> = mutableListOf()
    private var allNotification: MutableList<TrackNotificationAttribute> = mutableListOf()
    private var reads: MutableList<TrackNotificationAttribute> = mutableListOf()
    private var unReads: MutableList<TrackNotificationAttribute> = mutableListOf()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(LayoutInflater.from(requireContext()), R.layout.general_notification_fragment, container, false)
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(GeneralNotificationViewModel::class.java)
        init()
    }

    private fun init() {
        viewModel.setActivity(requireActivity())
        initRecyclerView()
        observe()
        apiGetNotification(be_read = false)
    }

    private fun initRecyclerView() {
        gnAdapter = GeneralNotificationAdapter(
            notifications, object : GeneralNotificationListener {
                override fun onItemClick(item: TrackNotificationAttribute, position: Int) {
                    val intent = Intent(requireContext(), ComplaintDetailActivity::class.java)
                    item.complaint_id?.let { intent.putExtra("complaint_id", it) }
                    intent.putExtra("with_notification", true)
                    startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
                }
            })

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = gnAdapter
        }

        notifications.add(0, GeneralNotification(0, GeneralNotification.TYPE_UNREAD, reads, unReads))
        notifications.add(1, GeneralNotification(1, GeneralNotification.TYPE_READ, reads, unReads))
        refreshAdapter()
    }

    private fun refreshAdapter() {
        gnAdapter.notifyDataSetChanged()
    }

    private fun refreshAdapterPosition(position: Int) {
        gnAdapter.notifyItemChanged(position)
    }

    private fun observe() {
        viewModel.getLoading().observe(viewLifecycleOwner, Observer {
            if (it) binding.progressBar.visibility = View.VISIBLE
            else binding.progressBar.visibility = View.GONE
        })
        viewModel.getReqRead().observe(viewLifecycleOwner, Observer{ response ->
            if (response.isSuccessful) {
                val result = Gson().fromJson(response.body().toString(), TrackNotification::class.java)
                result.let { list ->
                    list?.applicationSystem.let { applicationSystem ->
                        if (applicationSystem?.code == ResponseStatus.SUCCESS){
                            list?.data?.attribute?.let {
                                reads.clear()
                                reads.addAll(it)
                                refreshAdapterPosition(0)
                            }
                        } else applicationSystem?.message?.let {
                            ToastNotification.show(requireActivity(), it)
                        }
                    }
                }
            }
        })

        viewModel.getReqUnRead().observe(viewLifecycleOwner, Observer{ response ->
            viewModel.apiGetNotification(true)
            if (response.isSuccessful) {
                val result = Gson().fromJson(response.body().toString(), TrackNotification::class.java)
                result.let { list ->
                    list?.applicationSystem.let { applicationSystem ->
                        if (applicationSystem?.code == ResponseStatus.SUCCESS){
                            list?.data?.attribute?.let {
                                unReads.clear()
                                unReads.addAll(it)
                                refreshAdapterPosition(1)
                            }
                        } else applicationSystem?.message?.let {
                            ToastNotification.show(requireActivity(), it)
                        }
                    }
                }
            }
        })
    }

    /*
    * Api
    * */

    private fun apiGetNotification(be_read: Boolean, current: String = "0") {
        viewModel.apiGetNotification(be_read, current)
    }

}