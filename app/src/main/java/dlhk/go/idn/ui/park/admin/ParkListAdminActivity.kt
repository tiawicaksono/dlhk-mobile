package dlhk.go.idn.ui.park.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ProtocolCode
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.databinding.ActivityParkListBinding
import dlhk.go.idn.models.Park
import dlhk.go.idn.models.ParkList
import dlhk.go.idn.ui.park.admin.component.OptionParkDialog
import dlhk.go.idn.ui.park.admin.component.ParkListAdminAdapter
import dlhk.go.idn.ui.park.component.ParkListViewModel
import dlhk.go.idn.utils.Constants

class ParkListAdminActivity : BaseActivity(), SwipeRefreshLayout.OnRefreshListener {
    private lateinit var binding: ActivityParkListBinding
    private lateinit var viewModel: ParkListViewModel
    private lateinit var parkListAdapter: ParkListAdminAdapter
    private lateinit var linearLayoutManager: LinearLayoutManager
    private lateinit var result: ParkList
    private var isLoadMore: Boolean = false
    private var isRequest: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_park_list)
        viewModel = ViewModelProvider(this).get(ParkListViewModel::class.java)
        viewModel.setActivity(this)
        init()
    }

    private fun init() {
        initToolbar()
        initListener()
        initParkList()
        setObserve()
        apiGetParks()
        if (MUser?.role == Constants.ADMIN || MUser?.role == Constants.ADMIN) {
            initViewAdmin()
        }
    }

    private fun initToolbar() {
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar, getString(R.string.title_park_information), R.color.white)
    }

    private fun initListener() {
        binding.swipeContainer.setOnRefreshListener(this)
    }

    private fun initViewAdmin() {
        binding.btCreate.visibility = View.VISIBLE
        binding.btCreate.setOnClickListener {
            toCreatePark()
        }
    }

    private fun toCreatePark() {
        val intent = Intent(this, CreateParkActivity::class.java)
        startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
    }

    private fun toEditPark(park: Park) {
        val intent = Intent(this, CreateParkActivity::class.java)
        intent.putExtra("editMode", true)
        intent.putExtra("park", Gson().toJson(park))
        startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
    }

    private fun initParkList() {
        parkListAdapter = ParkListAdminAdapter(viewModel.getParks(), object : ParkListAdminAdapter.ParkListener {
            override fun itemClicked() {

            }

            override fun optionClicked(park: Park) {
                optionDialog(park)
            }

        })
        linearLayoutManager = LinearLayoutManager(this@ParkListAdminActivity)
        binding.recyclerView.apply {
            layoutManager = linearLayoutManager
            adapter = parkListAdapter
        }

        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener(){
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val countItem = linearLayoutManager.itemCount
                val lastVisiblePosition = linearLayoutManager.findLastCompletelyVisibleItemPosition()
                val isLastPosition = countItem.minus(1) == lastVisiblePosition
                if (isLastPosition) {
                    result.data?.dataProvider?.next?.let {n ->
                        if (n > -1){
                            isLoadMore = true
                            if (!isRequest) {
                                isRequest = true
                                apiGetParks(n)
                            }
                        }
                    }
                }

            }
        })
    }

    private fun optionDialog(park: Park) {
        val optionParkDialog = OptionParkDialog()
        park.name.let { optionParkDialog.setTitle(it) }
        optionParkDialog.setListener(object : OptionParkDialog.ItemClickListener {
            override fun onEdit() {
                toEditPark(park)
                optionParkDialog.dismiss()
            }

            override fun onDelete() {
                apiDelete(park)
                optionParkDialog.dismiss()
            }

        })
        optionParkDialog.isCancelable = false
        optionParkDialog.show(supportFragmentManager,"option_dialog")
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ProtocolCode.REQUEST_CODE) {
            if (resultCode == ProtocolCode.RESULT_CODE) {
                apiGetParks()
            }
        }
    }

    /**
     * Api
     **/

    private fun setObserve() {
        viewModel.getReqParks().observe(this, Observer {
            if (it.isSuccessful) {
                result = Gson().fromJson(it.body().toString(), ParkList::class.java)
                result.let { list ->
                    list.applicationSystem.let { applicationSystem ->
                        if (applicationSystem.code == ResponseStatus.SUCCESS){
                            list.data?.attribute?.let { a ->
                                if (isLoadMore) {
                                    viewModel.getParks().addAll(a as MutableList<Park>)
                                } else {
                                    viewModel.getParks().clear()
                                    viewModel.getParks().addAll(a as MutableList<Park>)
                                }
                                parkListAdapter.notifyDataSetChanged()
                            }
                        } else applicationSystem.message.let { msg ->
                            ToastNotification.show(this, msg)
                        }
                    }
                }
            }
        })

        viewModel.getLoading().observe(this, Observer {
            if (it) {
                if (!binding.swipeContainer.isRefreshing)
                binding.progressBar.visibility = View.VISIBLE
            } else {
                isRequest = false
                isLoadMore = false
                binding.swipeContainer.isRefreshing = false
                binding.progressBar.visibility = View.GONE
            }
        })

        viewModel.getReqDeletePark().observe(this, Observer {
            if (it.isSuccessful) {
                result = Gson().fromJson(it.body().toString(), ParkList::class.java)
                result.let { list ->
                    list.applicationSystem.let { applicationSystem ->
                        if (applicationSystem.code == ResponseStatus.SUCCESS){
                            onRefresh()
                        } else applicationSystem.message.let { msg ->
                            ToastNotification.show(this, msg)
                        }
                    }
                }
            }
        })
    }

    private fun apiGetParks(current: Int = 0) {
        viewModel.apiParkList(current)
    }

    private fun apiDelete(park: Park) {
        viewModel.apiDeletePark(park.id)
    }

    override fun onRefresh() {
        viewModel.getParks().clear()
        apiGetParks()
    }
}