package dlhk.go.idn.ui.division.admin

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.ActivityMonitorComplaintForAdminDivisionBinding
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.models.DataPengaduan
import dlhk.go.idn.models.DataPengaduanResponse
import dlhk.go.idn.models.Total
import dlhk.go.idn.ui.monitoring.DataPengaduanListener
import kotlinx.android.synthetic.main.belum_ada_pengaduan.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

class MonitorComplaintForAdminDivisionActivity : BaseActivity() {
    private lateinit var bind: ActivityMonitorComplaintForAdminDivisionBinding
    private var result: DataPengaduanResponse? = null
    private var linearLayoutManager: LinearLayoutManager? = null
    private var dataPengaduanAdapter: ComplaintDataAdminDivisionAdapter? = null
    private var data: MutableList<ComplaintItems> = mutableListOf()
    private var dateSelected: String? = ""
    private var orderBy = DataProvider?.DESC
    private var total: Total? = null
    private var isLoadMore = false
    private var isRequest = false
    private var type: String? = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = DataBindingUtil.setContentView(this, R.layout.activity_monitor_complaint_for_admin_division)
        bind.activity = this
        type = intent.getStringExtra("type")
        setView()
    }

    private fun setView() {
        when (type) {
            DataPengaduan.STATUS_TOTAL -> {
                type = ""
                setToolbar(getString(R.string.title_total_complaint)) }
            DataPengaduan.STATUS_AD_FORWARDED -> { setToolbar(getString(R.string.title_new_complaint)) }
            DataPengaduan.STATUS_PROGRESS -> { setToolbar(getString(R.string.title_onprogress_complaint)) }
            DataPengaduan.STATUS_DONE -> { setToolbar(getString(R.string.title_done_complaint)) }
            DataPengaduan.STATUS_ACCEPTED -> { setToolbar(getString(R.string.title_accept_complaint_list)) }
            DataPengaduan.STATUS_REJECTED -> { setToolbar(getString(R.string.title_rejected_complaint_list)) }
            else -> { setToolbar(getString(R.string.monitor_pengaduan)) }
        }
        initRecyclerView()
        apiReport(DataProvider.PAGE_FIRST)
        bind.swipeContainer.setOnRefreshListener {
            apiReport(DataProvider.PAGE_FIRST)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun onBackPressed() {
        setResult(ProtocolCode.RESULT_CODE)
        finish()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_search){
            val intent = Intent(this@MonitorComplaintForAdminDivisionActivity, SearchComplaintAdminDivisionActivity::class.java)
            intent.putExtra("type", type)
            startActivity(intent)
        }
        return super.onOptionsItemSelected(item)
    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.monitor_pengaduan, menu)
        return true
    }

    private fun initRecyclerView(){
        if (dataPengaduanAdapter == null) {
            dataPengaduanAdapter =
                ComplaintDataAdminDivisionAdapter(
                    data,
                    this,
                    object : DataPengaduanListener {
                        override fun onItemClick(dataPengaduan: ComplaintItems) {
                            val strDataPengaduan = Gson().toJson(dataPengaduan)
                            val intent = Intent(
                                this@MonitorComplaintForAdminDivisionActivity,
                                ComplaintDetailForAdminDivisionActivity::class.java
                            )
                            intent.putExtra("strDataPengaduan", strDataPengaduan)
                            startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
                        }
                    }
                )
            linearLayoutManager = LinearLayoutManager(this)
            bind.recyclerView.layoutManager = linearLayoutManager
            bind.recyclerView.adapter = dataPengaduanAdapter
            bind.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener(){
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    val countItem = linearLayoutManager?.itemCount
                    val lastVisiblePosition = linearLayoutManager?.findLastCompletelyVisibleItemPosition()
                    val isLastPosition = countItem?.minus(1) == lastVisiblePosition
                    result?.data?.dataProvider?.total?.let { total ->
                        countItem?.let {
                            if (isLastPosition && it < total) {
                                result?.data?.dataProvider?.next?.let { n ->
                                    if (n > -1) {
                                        isLoadMore = true
                                        if (!isRequest){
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

    fun sort() {
        isLoadMore = false
        orderBy = if (orderBy == DataProvider.DESC) DataProvider.ASC else DataProvider.DESC
        apiReport(DataProvider.PAGE_FIRST)
    }

    fun filterDate() {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(this, DatePickerDialog.OnDateSetListener { _, year, _, dayOfMonth ->
            dateSelected = "$year-$month-$dayOfMonth"
            isLoadMore = false
            apiReport(DataProvider.PAGE_FIRST)
        }, year, month, day)
        dpd.show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ProtocolCode.REQUEST_CODE) {
            if (resultCode == ProtocolCode.RESULT_CODE)  apiReport(DataProvider.PAGE_FIRST)
        }
    }

    /*
    * API
    * */

    private fun apiReport(current: String){
        if (InternetConnection.checkConnection(this@MonitorComplaintForAdminDivisionActivity)){
            if (!bind.swipeContainer.isRefreshing) showProgressBar()
            val postRepository = Repository.create()
            if (type == null) type = ""
            postRepository.dataAdminDivision(
                SessionManager.getToken(this@MonitorComplaintForAdminDivisionActivity).toString(), type!!, "",
            current,
            SessionManager.getUser(this@MonitorComplaintForAdminDivisionActivity)?.division_code.toString(),
            dateSelected,
            orderBy)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        isRequest = false
                        if (bind.swipeContainer.isRefreshing) bind.swipeContainer.isRefreshing = false
                        hideProgressBar()
                        ToastNotification.show(this@MonitorComplaintForAdminDivisionActivity,
                            getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        isRequest = false
                        if (bind.swipeContainer.isRefreshing) bind.swipeContainer.isRefreshing = false
                        hideProgressBar()
                        Log.v("RESPONSE", response.body().toString())
                        if (response.isSuccessful){
                            result = Gson().fromJson(response.body()?.toString(),
                                DataPengaduanResponse::class.java)
                            if (result?.applicationSystem!=null){
                                if (result?.applicationSystem?.code == ResponseStatus.SUCCESS){
                                    if (isLoadMore){
                                        data.addAll(result?.data?.attribute!!)
                                        dataPengaduanAdapter?.notifyDataSetChanged()
                                        isLoadMore = false
                                    }  else {
                                        data.clear()
                                        total = result?.data?.total
                                        result?.data?.attribute?.let {
                                            data.addAll(result?.data?.attribute!!)
                                            if (data.size > 0){
                                                bind.root.rlNoResult.visibility = View.GONE
                                                dataPengaduanAdapter?.notifyDataSetChanged()
                                                Transition.fadeIn(bind.recyclerView,this@MonitorComplaintForAdminDivisionActivity)
                                            } else {
                                                setNoDataResult()
                                            }
                                        } ?: setNoDataResult()
                                    }

                                } else ToastNotification.show(this@MonitorComplaintForAdminDivisionActivity, result?.applicationSystem?.message.toString())
                            }
                        } else {  Log.e("GET_GROUP_ERR", response.message()) }
                    }
                })
        } else this@MonitorComplaintForAdminDivisionActivity.let { Alert.noConnectionDialog(it) }
    }

    fun setNoDataResult(){
        bind.root.rlNoResult.visibility = View.VISIBLE
        bind.root.imageNoResult.setImageDrawable(ContextCompat.getDrawable(this@MonitorComplaintForAdminDivisionActivity, R.drawable.img_empty_report))
    }

    private fun showProgressBar() {
        if (isLoadMore) bind.progressBarNext.visibility = View.VISIBLE
        else Transition.fadeIn(bind.spinKit, this) }
    private fun hideProgressBar() {
        if (isLoadMore) bind.progressBarNext.visibility = View.GONE
        else Transition.fadeOut(bind.spinKit, this) }
}