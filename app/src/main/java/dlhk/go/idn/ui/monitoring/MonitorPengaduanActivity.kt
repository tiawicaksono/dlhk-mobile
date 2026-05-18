package dlhk.go.idn.ui.monitoring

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
import dlhk.go.idn.component.FilterPengaduan
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.ActivityMonitorPengaduanBinding
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.models.DataPengaduanResponse
import dlhk.go.idn.models.Total
import dlhk.go.idn.ui.complaint.ComplaintDetailActivity
import dlhk.go.idn.ui.monitoring.adapter.ComplaintDataAdapter
import kotlinx.android.synthetic.main.belum_ada_pengaduan.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MonitorPengaduanActivity : BaseActivity() {
    private lateinit var bind: ActivityMonitorPengaduanBinding
    private var dataPengaduanAdapter: ComplaintDataAdapter? = null
    private var data: MutableList<ComplaintItems> = mutableListOf()
    private var result: DataPengaduanResponse? = null
    private var linearLayoutManager: LinearLayoutManager? = null
    private var isLoadMore = false
    private var isRequest = false
    private var total: Total? = null
    private var type: String? = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = DataBindingUtil.setContentView(this, R.layout.activity_monitor_pengaduan)
        bind.activity = this
        type = intent.getStringExtra("type")
        setView()
    }

    private fun setView() {
        setToolbar(getString(R.string.monitor_pengaduan))
        initRecyclerView()
        apiReport(DataProvider.PAGE_FIRST)
        bind.swipeContainer.setOnRefreshListener {
            isLoadMore = false
            apiReport(DataProvider.PAGE_FIRST)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_search){
            val intent = Intent(this@MonitorPengaduanActivity, SearchComplaintMonitorActivity::class.java)
            intent.putExtra("type", type)
            startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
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
                ComplaintDataAdapter(
                    data,
                    this,
                    object : DataPengaduanListener {
                        override fun onItemClick(dataPengaduan: ComplaintItems) {
                            val strDataPengaduan = Gson().toJson(dataPengaduan)
                            val intent = Intent(this@MonitorPengaduanActivity, ComplaintDetailActivity::class.java)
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
                                isLoadMore = true
                                result?.data?.dataProvider?.next?.let {n ->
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

    fun openFilterWindow() {

        val filterPengaduan = FilterPengaduan.Builder(this@MonitorPengaduanActivity, total,
            FilterPengaduan.OnClickListener {
                println(it)

            }).build()
        filterPengaduan.showPopWin(this@MonitorPengaduanActivity)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ProtocolCode.REQUEST_CODE) {
            if (resultCode == ProtocolCode.RESULT_CODE)  {
                isLoadMore = false
                apiReport(DataProvider.PAGE_FIRST)
            }
        }
    }

    /*
    * API
    * */

    private fun apiReport(current: String){
        if (InternetConnection.checkConnection(this@MonitorPengaduanActivity)){
            if (!bind.swipeContainer.isRefreshing) showProgressBar()
            val postRepository = Repository.create()
            if (type == null) type = ""
            postRepository.dataPju(
                SessionManager.getToken(this@MonitorPengaduanActivity).toString(), type!!, "","",
                current)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        isRequest = false
                        if (bind.swipeContainer.isRefreshing) bind.swipeContainer.isRefreshing = false
                        hideProgressBar()
                        ToastNotification.show(this@MonitorPengaduanActivity,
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
                                    if (isLoadMore) {
                                        data.addAll(result?.data?.attribute!!)
                                        dataPengaduanAdapter?.notifyDataSetChanged()
                                        isLoadMore = false
                                    } else {
                                        data.clear()
                                        total = result?.data?.total
                                        data.addAll(result?.data?.attribute!!)
                                        if (data.size > 0){
                                            bind.root.rlNoResult.visibility = View.GONE
                                            dataPengaduanAdapter?.notifyDataSetChanged()
                                            Transition.fadeIn(bind.recyclerView,this@MonitorPengaduanActivity)
                                        } else {
                                            setNoDataResult()
                                        }
                                    }

                                } else ToastNotification.show(this@MonitorPengaduanActivity, result?.applicationSystem?.message.toString())
                            }
                        } else {
                            isLoadMore = false
                            Log.e("GET_GROUP_ERR", response.message()) }
                    }
                })
        } else this@MonitorPengaduanActivity.let { Alert.noConnectionDialog(it) }
    }

    fun setNoDataResult(){
        bind.root.rlNoResult.visibility = View.VISIBLE
        bind.root.imageNoResult.setImageDrawable(ContextCompat.getDrawable(this@MonitorPengaduanActivity, R.drawable.img_empty_report))
    }

    private fun showProgressBar() {
        if (isLoadMore)  bind.progressBarNext.visibility = View.VISIBLE
        else Transition.fadeIn(bind.spinKit, this) }
    private fun hideProgressBar() {
        if (isLoadMore)  bind.progressBarNext.visibility = View.GONE
        else Transition.fadeOut(bind.spinKit, this) }
}