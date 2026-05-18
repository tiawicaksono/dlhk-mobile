package dlhk.go.idn.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.FragmentDashboardAdminBinding
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.*
import dlhk.go.idn.ui.admin.ComplaintDetailForAdminActivity
import dlhk.go.idn.ui.admin.MonitorComplaintForAdminActivity
import dlhk.go.idn.ui.dashboard.component.DashboardViewModel
import dlhk.go.idn.ui.division.admin.ComplaintDetailForAdminDivisionActivity
import dlhk.go.idn.ui.division.admin.MonitorComplaintForAdminDivisionActivity
import dlhk.go.idn.ui.monitoring.DataPengaduanListener
import dlhk.go.idn.ui.monitoring.adapter.ComplaintDataAdapter
import dlhk.go.idn.utils.Constants
import kotlinx.android.synthetic.main.belum_ada_pengaduan.view.*

class DashboardFragment : Fragment(), SwipeRefreshLayout.OnRefreshListener, View.OnClickListener {
    private lateinit var binding: FragmentDashboardAdminBinding
    private val viewModel: DashboardViewModel by viewModels()
    private var complaintDataAdapter: ComplaintDataAdapter? = null
    private var linearLayoutManager: LinearLayoutManager? = null
    private var complaintItems: MutableList<ComplaintItems> = mutableListOf()

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.fragment_dashboard_admin, container, false)
        viewModel.setActivity(requireActivity())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init()
    }

    private fun init() {
        binding.swipeContainer.setOnRefreshListener(this)
        binding.btnSeeAll.setOnClickListener(this)
        binding.complaintData.btnNew.setOnClickListener(this)
        binding.complaintData.btnProcess.setOnClickListener(this)
        binding.complaintData.btnDecline.setOnClickListener(this)
        binding.complaintData.btnDone.setOnClickListener(this)
        binding.complaintData.btnTotal.setOnClickListener(this)
        initNewComplaintList()
        observe()
        apiComplaintData()
    }

    private fun updateComplaint(dComplaintCount: DashboardComplaintCount) {
        dComplaintCount.total?.let { t -> binding.complaintData.tvComplaintTotal.text = t.toString() }
        dComplaintCount.progress?.let { t -> binding.complaintData.tvComplaintProcess.text = t.toString() }
        dComplaintCount.done?.let { t -> binding.complaintData.tvComplaintDone.text = t.toString() }
        dComplaintCount.new?.let { t -> binding.complaintData.tvComplaintNew.text = t.toString() }
        dComplaintCount.reject?.let { t -> binding.complaintData.tvComplaintDecline.text = t.toString() }
    }

    private fun initNewComplaintList() {
        if (complaintDataAdapter == null) {
            complaintDataAdapter = ComplaintDataAdapter(
                complaintItems,
                requireContext(),
                object : DataPengaduanListener {
                    override fun onItemClick(dataPengaduan: ComplaintItems) {
                        if (MUser.getRole(requireActivity()) == Constants.ADMIN_DIVISION) {
                            val strDataPengaduan = Gson().toJson(dataPengaduan)
                            val intent = Intent(requireContext(), ComplaintDetailForAdminDivisionActivity::class.java)
                            intent.putExtra("strDataPengaduan", strDataPengaduan)
                            startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
                        } else {
                            val strDataPengaduan = Gson().toJson(dataPengaduan)
                            val intent = Intent(requireContext(), ComplaintDetailForAdminActivity::class.java)
                            intent.putExtra("strDataPengaduan", strDataPengaduan)
                            startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
                        }

                    }
                }
            )
            linearLayoutManager.let { linearLayoutManager  = LinearLayoutManager(requireContext()) }
            binding.rvDashboard.let {
                it.layoutManager = linearLayoutManager
                it.adapter = complaintDataAdapter
            }
        }
    }

    private fun setNoNewComplaintData() {
        binding.tvNewComplaintNoResult.visibility = View.VISIBLE
    }

    private fun toMonitorComplaint(type: String) {
        if (MUser.getRole(requireActivity()) == Constants.ADMIN_DIVISION) {
            val intent = Intent(activity, MonitorComplaintForAdminDivisionActivity::class.java)
            intent.putExtra("type", type)
            startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
        } else {
            val intent = Intent(activity, MonitorComplaintForAdminActivity::class.java)
            intent.putExtra("type", type)
            startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ProtocolCode.REQUEST_CODE) {
            if (resultCode == ProtocolCode.RESULT_CODE){
                apiComplaintData()
            }
        }
    }

    override fun onClick(v: View?) {
        when (v) {
            binding.btnSeeAll -> {
                toMonitorComplaint(DataPengaduan.STATUS_TOTAL)
            }
            binding.complaintData.btnNew -> {
                if (MUser.getRole(requireActivity()) == Constants.ADMIN_DIVISION)
                    toMonitorComplaint(DataPengaduan.STATUS_AD_FORWARDED)
                else
                    toMonitorComplaint(DataPengaduan.STATUS_NEW)
            }
            binding.complaintData.btnProcess -> {
                toMonitorComplaint(DataPengaduan.STATUS_PROGRESS)
            }
            binding.complaintData.btnDecline -> {
                toMonitorComplaint(DataPengaduan.STATUS_REJECTED)
            }
            binding.complaintData.btnDone -> {
                toMonitorComplaint(DataPengaduan.STATUS_DONE)
            }
            binding.complaintData.btnTotal -> {
                toMonitorComplaint(DataPengaduan.STATUS_TOTAL)
            }
        }
    }

    /*
    * API REQUEST
    * */
    private fun observe() {
        viewModel.getComplaintData().observe(viewLifecycleOwner, Observer {
            if (SessionManager.getUser(requireActivity())?.role.toString() == Constants.ADMIN_DIVISION)
                apiReportAdminDivision("0", DataPengaduan.STATUS_AD_FORWARDED)
            else
                viewModel.apiNewComplaint(requireActivity())

            if (it.isSuccessful){
                val dashboard = Gson().fromJson(it.body(), Dashboard::class.java)
                dashboard.applicationSystem?.let { aps ->
                    if (aps.code == ResponseStatus.SUCCESS){
                        dashboard.data?.complaint?.let { c -> updateComplaint(c) }
                    }
                }
            } else {  Log.e("GET_GROUP_ERR", it.message()) }
        })

        viewModel.getNewComplaint().observe(viewLifecycleOwner, Observer {
            if (it.isSuccessful) {
                val result =
                    Gson().fromJson(it.body()?.toString(), DataPengaduanResponse::class.java)
                result?.applicationSystem?.let { aps ->
                    if (aps.code == ResponseStatus.SUCCESS) {
                        complaintItems.clear()
                        result.data?.attribute?.let { d ->
                            complaintItems.addAll(d)
                            if (complaintItems.size > 0) {
                                binding.tvNewComplaintNoResult.visibility = View.GONE
                                complaintDataAdapter?.notifyDataSetChanged()
                            } else {
                                setNoNewComplaintData()
                            }
                        }
                    } else ToastNotification.show(requireActivity(), aps.message)
                }
            } else {
                Log.e("GET_GROUP_ERR", it.message())
            }
        })

        viewModel.getLoading().observe(viewLifecycleOwner, Observer {
            if (it) {
                showProgressBar()
            } else {
                hideProgressBar()
            }
        })

        viewModel.getError().observe(viewLifecycleOwner, Observer {
            Log.e("ERR", "ERROR API REQUEST")
        })
    }

    private fun apiComplaintData(){
        viewModel.apiComplaintData(requireActivity())
    }

    private fun apiReportAdminDivision(current: String = "0", status: String = ""){
        viewModel.apiReportAdminDivision(current, status)
    }

    private fun showProgressBar() {
        if (!binding.swipeContainer.isRefreshing) Transition.fadeIn(binding.loading, requireActivity()) }
    private fun hideProgressBar() {
        if (!binding.swipeContainer.isRefreshing) Transition.fadeOut(binding.loading, requireActivity())
        if (binding.swipeContainer.isRefreshing) binding.swipeContainer.isRefreshing = false
    }
    override fun onRefresh() {
        apiComplaintData()
    }
}