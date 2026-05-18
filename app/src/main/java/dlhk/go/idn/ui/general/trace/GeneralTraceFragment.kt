package dlhk.go.idn.ui.general.trace

import android.content.Intent
import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.GeneralTraceFragmentBinding
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.models.DataPengaduanResponse
import dlhk.go.idn.ui.complaint.ComplaintDetailActivity
import dlhk.go.idn.ui.general.trace.component.GeneralTraceListAdapter
import dlhk.go.idn.ui.general.trace.component.GeneralTraceViewModel
import dlhk.go.idn.ui.general.trace.component.TraceListener

class GeneralTraceFragment : Fragment() {
    private lateinit var binding: GeneralTraceFragmentBinding
    private lateinit var generalTraceListAdapter: GeneralTraceListAdapter
    private lateinit var linearLayoutManager: LinearLayoutManager
    private var items: MutableList<ComplaintItems> = mutableListOf()
    private var result: DataPengaduanResponse? = null
    private var keyword = ""
    private var isRequest = false
    private var isLoadMore = false

    companion object {
        fun newInstance() = GeneralTraceFragment()
    }

    private lateinit var viewModel: GeneralTraceViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.general_trace_fragment, container, false)
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(GeneralTraceViewModel::class.java)
        init()
    }

    private fun init() {
        viewModel.setActivity(requireActivity())
        initSwipe()
        initSearch()
        initRecyclerView()
        observe()
        viewModel.apiGetReports("0")
    }

    private fun initSwipe() {
        binding.swipeContainer.setOnRefreshListener {
            isLoadMore = false
            viewModel.apiGetReports(DataProvider.PAGE_FIRST)
        }
    }

    private fun initSearch() {
        binding.etSearch.addTextChangedListener(searchWatcher)
    }

    private val searchWatcher = object : TextWatcher {
        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            binding.progressBar.visibility = View.VISIBLE
            keyword = p0.toString()
            Handler().postDelayed({
                viewModel.apiGetReports("0", p0.toString())
            }, 2000)
        }
        override fun afterTextChanged(p0: Editable?) {}
    }

    private fun initRecyclerView() {
        generalTraceListAdapter = GeneralTraceListAdapter(items, object : TraceListener {
            override fun onItemClick(item: ComplaintItems, position: Int) {
                val intent = Intent(requireContext(), ComplaintDetailActivity::class.java)
                intent.putExtra("complaint_id", item.id)
                intent.putExtra("with_notification", false)
                startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
            }
        })
        linearLayoutManager = LinearLayoutManager(context)
        binding.recyclerView.apply {
            layoutManager = linearLayoutManager
            adapter = generalTraceListAdapter
        }

        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener(){
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val countItem = linearLayoutManager.itemCount
                val lastVisiblePosition = linearLayoutManager.findLastCompletelyVisibleItemPosition()
                val isLastPosition = countItem.minus(1) == lastVisiblePosition
                if (keyword.isEmpty())
                    if (isLastPosition) {
                        result?.data?.dataProvider?.next?.let {n ->
                            if (n > -1){
                                isLoadMore = true
                                if (!isRequest) {
                                    isRequest = true
                                    viewModel.apiGetReports(n.toString())
                                }
                            }
                        }
                    }
            }
        })
    }

    private fun setNoResult() {
        binding.tvNoResult.visibility = View.VISIBLE
        if (binding.etSearch.text.toString().isNotEmpty()) {
            binding.tvNoResult.text = getString(R.string.msg_search_report_not_found)
        } else {
            binding.tvNoResult.text = getString(R.string.msg_report_not_fount)
        }
    }

    private fun observe() {
        viewModel.getLoading().observe(viewLifecycleOwner, Observer {
            if (binding.swipeContainer.isRefreshing) binding.swipeContainer.isRefreshing = false
            if (it) {
                if (!binding.swipeContainer.isRefreshing) {
                    if (isLoadMore) binding.progressBarNext.visibility = View.VISIBLE
                    else binding.progressBar.visibility = View.VISIBLE
                }
            } else {
                isRequest = false
                binding.progressBar.visibility = View.GONE
                binding.progressBarNext.visibility = View.GONE
            }
        })

        viewModel.getSuccess().observe(viewLifecycleOwner, Observer { response ->
            if (response.isSuccessful) {
                result = Gson().fromJson(
                    response.body()?.toString(),
                    DataPengaduanResponse::class.java
                )
                if (result?.applicationSystem != null) {
                    if (result?.applicationSystem?.code == ResponseStatus.SUCCESS) {
                        if (isLoadMore) {
                            val posStart = items.size
                            items.addAll(result?.data?.attribute!!)
                            generalTraceListAdapter.notifyItemRangeInserted(posStart, items.size)
                            isLoadMore = false
                        } else {
                            items.clear()
                            items.addAll(result?.data?.attribute!!)
                            if (items.size > 0) {
                                binding.tvNoResult.visibility = View.GONE
                                generalTraceListAdapter.notifyDataSetChanged()
                                Transition.fadeIn(binding.recyclerView, requireContext())
                            } else {
                                setNoResult()
                            }
                        }

                    } else ToastNotification.show(
                        requireActivity(),
                        result?.applicationSystem?.message.toString()
                    )
                }
            } else {
                isLoadMore = false
                Log.e("GET_GROUP_ERR", response.message())
            }
        })

        viewModel.getError().observe(viewLifecycleOwner, Observer {
            ToastNotification.show(
                viewModel.getActivity(),
                viewModel.getActivity().getString(R.string.terjadi_kesalahan_coba_lagi)
            )
        })
    }
}