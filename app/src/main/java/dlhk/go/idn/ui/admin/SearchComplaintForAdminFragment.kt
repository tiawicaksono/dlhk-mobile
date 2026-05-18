package dlhk.go.idn.ui.admin

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.models.DataPengaduan
import dlhk.go.idn.models.Total
import dlhk.go.idn.ui.monitoring.DataPengaduanListener
import dlhk.go.idn.ui.monitoring.adapter.ComplaintDataAdapter
import dlhk.go.idn.models.DataPengaduanResponse
import kotlinx.android.synthetic.main.monitor_pengaduan_fragment.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SearchComplaintForAdminFragment : Fragment() {
    private var PARAM_KEYWORD = "keyword"
    private var PARAM_STATUS = "status"
    private lateinit var rlProgressBar: RelativeLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var rlTidakAdaHasil: RelativeLayout
    private lateinit var progressBarNext: ProgressBar
    private lateinit var imgResult: ImageView
    private lateinit var tvPesan: TextView
    private var result: DataPengaduanResponse? = null
    private var dataPengaduanAdapter: ComplaintDataAdapter? = null
    private var data: MutableList<ComplaintItems> = mutableListOf()
    private var linearLayoutManager: LinearLayoutManager? = null
    private var isLoadMore = false
    private var isRequest = false
    private var total: Total? = null
    private var paramStatus: String? =""
    private var paramKeyword: String? =""

    companion object {
        fun newInstance(keyword: String, status: String) =
            SearchComplaintForAdminFragment().apply {
                arguments = Bundle().apply {
                    putString(PARAM_KEYWORD, keyword)
                    putString(PARAM_STATUS, status)
                }
            }
    }

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.monitor_pengaduan_fragment, container, false)
        rlProgressBar = root.findViewById(R.id.rlProgressBar)
        recyclerView = root.findViewById(R.id.recyclerView)
        rlTidakAdaHasil = root.findViewById(R.id.rlNoResult)
        imgResult = root.findViewById(R.id.imageNoResult)
        tvPesan = root.findViewById(R.id.tvNoResultMessage)
        progressBarNext = root.findViewById(R.id.progressBarNext)
        return root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            paramKeyword = it.getString(PARAM_KEYWORD)
            paramStatus = it.getString(PARAM_STATUS)
        }
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRecyclerView()
        paramKeyword = arguments?.getString(PARAM_KEYWORD)
        apiReport(DataProvider.PAGE_FIRST)
        setRefresh()
    }

    private fun setRefresh() {
        if (swipeContainer != null){
            swipeContainer.setProgressBackgroundColorSchemeColor(ContextCompat.getColor(requireContext(), R.color.colorPrimary))
            swipeContainer.setColorSchemeColors(Color.WHITE)
            swipeContainer.setOnRefreshListener {
                isLoadMore = false
                apiReport(DataProvider.PAGE_FIRST)
                swipeContainer.isRefreshing = false
            }
        }
    }

    private fun initRecyclerView(){
        if (dataPengaduanAdapter == null) {
            dataPengaduanAdapter =
                ComplaintDataAdapter(
                    data,
                    requireContext(),
                    object : DataPengaduanListener {
                        override fun onItemClick(dataPengaduan: ComplaintItems) {
                            val strDataPengaduan = Gson().toJson(dataPengaduan)
                            val intent = Intent(context, ComplaintDetailForAdminActivity::class.java)
                            intent.putExtra("strDataPengaduan", strDataPengaduan)
                            startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
                        }
                    }
                )
            linearLayoutManager = LinearLayoutManager(requireContext())
            recyclerView.layoutManager = linearLayoutManager
            recyclerView.adapter = dataPengaduanAdapter
            recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener(){
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    val countItem = linearLayoutManager?.itemCount
                    val lastVisiblePosition = linearLayoutManager?.findLastCompletelyVisibleItemPosition()
                    val isLastPosition = countItem?.minus(1) == lastVisiblePosition
                    result?.data?.dataProvider?.total?.let {total ->
                        countItem?.let {
                            if (isLastPosition && it < total && paramKeyword.isNullOrEmpty()) {
                                isLoadMore = true
                                result?.data?.dataProvider?.next?.let { n ->
                                    if (n > -1){
                                        if (!isRequest) {
                                            isRequest = true
                                            apiReport(n.toString())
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == ProtocolCode.RESULT_CODE) {
            if (requestCode == ProtocolCode.REQUEST_CODE) {
                apiReport(DataProvider.PAGE_FIRST)
            }
        }
    }

    /*
    * API
    * */

    private fun apiReport(current: String){
        if (InternetConnection.checkConnection(requireActivity())){
            showProgressBar()
            if (paramStatus == DataPengaduan.STATUS_ACCEPTED) paramStatus = "F,G"
            val postRepository = Repository.create()
            postRepository.dataPju(
                SessionManager.getToken(requireActivity()).toString(),
                paramStatus!!,
                paramKeyword!!,
            "", current)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        isRequest = false
                        hideProgressBar()
                        ToastNotification.show(activity!!,
                            getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        isRequest = false
                        hideProgressBar()
                        Log.v("RESPONSE", response.body().toString())
                        if (response.isSuccessful){
                             result = Gson().fromJson(response.body()?.toString(),
                                DataPengaduanResponse::class.java)
                            if (result?.applicationSystem!=null){
                                if (result?.applicationSystem?.code == ResponseStatus.SUCCESS){
                                    if (isLoadMore) {
                                        data.addAll(result?.data?.attribute!!)
                                        dataPengaduanAdapter?.notifyDataSetChanged()
                                        isLoadMore = false
                                    } else {
                                        data.clear()
                                        total = result?.data?.total
                                        data.addAll(result?.data?.attribute!!)
                                        if (data.size > 0){
                                            rlTidakAdaHasil.visibility = View.GONE
                                            dataPengaduanAdapter?.notifyDataSetChanged()
                                        } else {
                                            setNoDataResult()
                                        }
                                    }

                                } else ToastNotification.show(activity!!, result?.applicationSystem?.message!!)
                            }
                        } else {  
                            isLoadMore = false
                            Log.e("GET_GROUP_ERR", response.message()) }
                    }
                })
        } else activity?.let { Alert.noConnectionDialog(it) }
    }

    fun setNoDataResult(){
        rlTidakAdaHasil.visibility = View.VISIBLE
        imgResult.setImageDrawable(ContextCompat.getDrawable(requireActivity(), R.drawable.img_empty_report))
    }

    fun showProgressBar() {
        if (isLoadMore) progressBarNext.visibility = View.VISIBLE
        else {
            rlProgressBar.visibility = View.VISIBLE
        }
    }
    fun hideProgressBar() {
        progressBarNext.visibility = View.GONE
        rlProgressBar.visibility = View.GONE
    }
}