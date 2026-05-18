package dlhk.go.idn.ui.dlhk_respon

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ProtocolCode
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.databinding.ActivityDlhkResponBinding
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.models.DataPengaduanResponse
import dlhk.go.idn.ui.complaint.ComplaintDetailActivity
import dlhk.go.idn.ui.dlhk_respon.component.DLHKResponAdapter
import dlhk.go.idn.ui.dlhk_respon.component.DLHKResponListener
import dlhk.go.idn.ui.dlhk_respon.component.DLHKResponViewModel

class DLHKResponActivity : BaseActivity() {
    private lateinit var binding: ActivityDlhkResponBinding
    private lateinit var viewModel: DLHKResponViewModel
    private lateinit var dlhkResponAdapter: DLHKResponAdapter
    private lateinit var linearLayoutManager: LinearLayoutManager
    private var items: MutableList<ComplaintItems> = mutableListOf()
    private var result: DataPengaduanResponse? = null
    private var isRequest = false
    private var isLoadMore = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_dlhk_respon)
        viewModel = ViewModelProvider(this).get(DLHKResponViewModel::class.java)

        init()
    }

    private fun init() {
        viewModel.setActivity(this)
        initToolbar()
        initResponseList()
        setObserve()
        apiGetResponse()
    }

    private fun initToolbar() {
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar, "DLHK Respon", R.color.white)
    }

    private fun initResponseList() {
        dlhkResponAdapter = DLHKResponAdapter(items, object : DLHKResponListener {
            override fun onItemClick(item: ComplaintItems, position: Int) {
                val intent = Intent(this@DLHKResponActivity, ComplaintDetailActivity::class.java)
                intent.putExtra("complaint_id", item.id)
                intent.putExtra("with_notification", false)
                startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
            }
        })
        linearLayoutManager = LinearLayoutManager(this)
        binding.recyclerView.apply {
            layoutManager = linearLayoutManager
            adapter = dlhkResponAdapter
        }

        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener(){
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val countItem = linearLayoutManager.itemCount
                val lastVisiblePosition = linearLayoutManager.findLastCompletelyVisibleItemPosition()
                val isLastPosition = countItem.minus(1) == lastVisiblePosition

                if (isLastPosition) {
                    println("IS LAST POSITION : "+isLastPosition+"COUNT ITEM : "+ countItem.minus(1) +" LAST POSITION :" + lastVisiblePosition +" NEXT :"+result?.data?.dataProvider?.next)
                    result?.data?.dataProvider?.next?.let {n ->
                        if (n > -1){
                            isLoadMore = true
                            if (!isRequest) {
                                isRequest = true
                                apiGetResponse(n)
                            }
                        }
                    }
                }
            }
        })
    }

    /**
     * Api
     * */

    private fun setObserve() {
        viewModel.getSuccess().observe(this, Observer { response ->
            isRequest = false
            if (response.isSuccessful) {
                result = Gson().fromJson(
                    response.body()?.toString(),
                    DataPengaduanResponse::class.java
                )
                Log.d("DATA PROVIDER", Gson().toJson(result?.data?.dataProvider))
                if (result?.applicationSystem != null) {
                    if (result?.applicationSystem?.code == ResponseStatus.SUCCESS) {
                        if (isLoadMore) {
                            val posStart = items.size
                            items.addAll(result?.data?.attribute!!)
                            dlhkResponAdapter.notifyItemRangeInserted(posStart, items.size)
                            isLoadMore = false
                        } else {
                            items.clear()
                            items.addAll(result?.data?.attribute!!)
                            if (items.size > 0) {
                                binding.tvNoResult.visibility = View.GONE
                                dlhkResponAdapter.notifyDataSetChanged()
                                Transition.fadeIn(binding.recyclerView, this)
                            } else {
                                binding.tvNoResult.visibility = View.VISIBLE
                            }
                        }

                    } else ToastNotification.show(
                        this,
                        result?.applicationSystem?.message.toString()
                    )
                }
            } else {
                isLoadMore = false
                Log.e("GET_GROUP_ERR", response.message())
            }
        })
    }

    private fun apiGetResponse(current: Int = 0) {
        viewModel.apiGetReports(current)
    }
}