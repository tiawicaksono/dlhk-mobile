package dlhk.go.idn.ui.division.coordinator

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.FragmentDivisionActivityBinding
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.models.DataPengaduan
import dlhk.go.idn.models.DivisionActivitiesResponse
import dlhk.go.idn.ui.monitoring.DataPengaduanListener
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"
class DivisionDoFragment : Fragment(), SwipeRefreshLayout.OnRefreshListener {
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var binding: FragmentDivisionActivityBinding
    private var result: DivisionActivitiesResponse? = null
    private var dataPengaduanAdapter: CoordinatorActivityAdapter? = null
    private var linearLayoutManager: LinearLayoutManager? = null
    private var data: MutableList<ComplaintItems> = mutableListOf()
    private var isLoadMore: Boolean = false
    private var isRequest = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.fragment_division_activity, container, false)
        binding.container.setOnRefreshListener(this)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRecyclerView()
        apiComplaint(DataProvider.PAGE_FIRST)
    }

    private fun initRecyclerView(){
        if (dataPengaduanAdapter == null) {
            dataPengaduanAdapter =
                CoordinatorActivityAdapter(data, requireContext(),
                    object : DataPengaduanListener {
                        override fun onItemClick(dataPengaduan: ComplaintItems) {
                            val strDataPengaduan = Gson().toJson(dataPengaduan)
                            val intent = Intent(requireContext(), CoordinatorComplaintDetailActivity::class.java)
                            intent.putExtra("from",
                                DivisionFragment.FROM_PROCESS
                            )
                            intent.putExtra("strDataPengaduan", strDataPengaduan)
                            startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
                        }
                    }
                )
            linearLayoutManager = LinearLayoutManager(requireContext())
            binding.recyclerView.layoutManager = linearLayoutManager
            binding.recyclerView.adapter = dataPengaduanAdapter
            binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener(){
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    val countItem = linearLayoutManager?.itemCount
                    val lastVisiblePosition = linearLayoutManager?.findLastCompletelyVisibleItemPosition()
                    val isLastPosition = countItem?.minus(1) == lastVisiblePosition

                    result?.data?.dataProvider?.total?.let {total ->
                        countItem?.let {
                            if (isLastPosition && it < total) {
                                isLoadMore = true
                                result?.data?.dataProvider?.next?.let {n ->
                                    if (n > -1){
                                        if (!isRequest){
                                            isRequest = true
                                            apiComplaint(n.toString())
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            })
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            DivisionDoFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }

        var isCancelProcess: Boolean? = false
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == ProtocolCode.RESULT_CODE) {
            if (requestCode == ProtocolCode.REQUEST_CODE) {
                isLoadMore = false
                apiComplaint(DataProvider.PAGE_FIRST)
                if (isCancelProcess!!)
                    DivisionFragment.openFragment?.apiComplaint(DataProvider.PAGE_FIRST)
                else DivisionFragment.doneFragment?.apiComplaint(DataProvider.PAGE_FIRST)
            }
        }
    }

    /*
    * API
    * */

    fun apiComplaint(current: String){
        if (InternetConnection.checkConnection(requireActivity())){
            if (!binding.container.isRefreshing) showProgressBar()
            val postRepository = Repository.create()
            postRepository.activities(
                SessionManager.getToken(requireActivity()).toString(), DataPengaduan.STATUS_PROGRESS,
                SessionManager.getUser(requireActivity())?.division_code.toString(),"", current)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        isRequest = false
                        Log.v("ERROR", t.message!!)
                        if (binding.container.isRefreshing) binding.container.isRefreshing = false
                        hideProgressBar()
                        ToastNotification.show(requireActivity(),
                            getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        isRequest = false
                        if (binding.container.isRefreshing) binding.container.isRefreshing = false
                        hideProgressBar()
                        Log.v("RESPONSE", response.body().toString())
                        if (response.isSuccessful){
                            result = Gson().fromJson(response.body()?.toString(),
                                DivisionActivitiesResponse::class.java)
                            if (result?.applicationSystem!=null){
                                if (result?.applicationSystem?.code == ResponseStatus.SUCCESS){
                                    if (isLoadMore) {
                                        data.addAll(result?.data?.attribute!!)
                                        dataPengaduanAdapter?.notifyDataSetChanged()
                                        isLoadMore = false
                                    } else {
                                        data.clear()
                                        data.addAll(result?.data?.attribute!!)
                                        if (data.size > 0){
                                            binding.containerResult.rlNoResult.visibility = View.GONE
                                            dataPengaduanAdapter?.notifyDataSetChanged()
                                            Transition.fadeIn(binding.recyclerView,requireActivity())
                                        } else { setNoDataResult() }
                                    }
                                } else ToastNotification.show(requireActivity(), result?.applicationSystem?.message.toString())
                            }
                        } else {  Log.e("GET_GROUP_ERR", response.message()) }
                    }
                })
        } else requireActivity().let { Alert.noConnectionDialog(it) }
    }

    fun setNoDataResult(){
        binding.containerResult.rlNoResult.visibility = View.VISIBLE
        binding.containerResult.imageNoResult.setImageDrawable(ContextCompat.getDrawable(requireActivity(), R.drawable.img_empty_report))
        binding.containerResult.tvNoResultMessage.text = activity?.getString(R.string.message_no_complaint)
    }

    private fun showProgressBar() {
        if (isLoadMore){
            binding.progressBarNext.visibility = View.VISIBLE
        }else{
            Transition.fadeIn(binding.spinKit, requireContext())
        }
    }
    private fun hideProgressBar() {
        if (isLoadMore) {
            binding.progressBarNext.visibility = View.GONE
        } else {
            Transition.fadeOut(binding.spinKit, requireContext())
        }
    }
    override fun onRefresh() {
        isLoadMore = false
        apiComplaint(DataProvider.PAGE_FIRST)
    }
}