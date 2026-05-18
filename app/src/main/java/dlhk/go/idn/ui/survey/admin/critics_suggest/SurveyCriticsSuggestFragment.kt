package dlhk.go.idn.ui.survey.admin.critics_suggest

import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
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
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.databinding.SurveyCriticsSuggestFragmentBinding
import dlhk.go.idn.models.CriticsSuggest
import dlhk.go.idn.models.CriticsSuggestList
import dlhk.go.idn.ui.survey.admin.critics_suggest.component.CriticsSuggestAdapter

class SurveyCriticsSuggestFragment : Fragment() {
    private lateinit var binding: SurveyCriticsSuggestFragmentBinding
    private lateinit var criticsAdapter: CriticsSuggestAdapter
    private lateinit var linearLayoutManager: LinearLayoutManager
    private lateinit var result: CriticsSuggestList
    private var isRequest = false
    private var isLoadMore = false

    companion object {
        fun newInstance() = SurveyCriticsSuggestFragment()
    }

    private lateinit var viewModel: SurveyCriticsSuggestViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.survey_critics_suggest_fragment, container, false)
        viewModel = ViewModelProvider(this).get(SurveyCriticsSuggestViewModel::class.java)
        viewModel.setActivity(requireActivity())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init()
    }

    private fun init() {
        initResultList()
        setObserve()
        apiGetCriticsSuggest()
    }

    private fun initResultList() {
        criticsAdapter = CriticsSuggestAdapter(viewModel.getCriticsSuggestList())
        linearLayoutManager = LinearLayoutManager(context)
        binding.recyclerView.apply {
            layoutManager = linearLayoutManager
            adapter = criticsAdapter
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
                                apiGetCriticsSuggest(n)
                            }
                        }
                    }
                }
            }
        })

        setNoResult()
    }

    private fun setNoResult() {
        if (viewModel.getCriticsSuggestList().size > 0) {
            binding.tvNoResult.visibility = View.GONE
        } else {
            binding.tvNoResult.visibility = View.VISIBLE
        }
    }

    /**
     * Api
     * */

    private fun setObserve() {
        viewModel.getSuccess().observe(viewLifecycleOwner, Observer {
            if (it.isSuccessful) {
                result = Gson().fromJson(it.body().toString(), CriticsSuggestList::class.java)
                result.let { list ->
                    list.applicationSystem.let { applicationSystem ->
                        if (applicationSystem.code == ResponseStatus.SUCCESS){
                            list.data?.attribute?.let { a ->
                                if (!isLoadMore) {
                                    viewModel.getCriticsSuggestList().clear()
                                }
                                viewModel.getCriticsSuggestList().addAll(a as MutableList<CriticsSuggest>)
                                criticsAdapter.notifyDataSetChanged()
                                setNoResult()
                            }
                        } else applicationSystem.message.let { msg ->
                            ToastNotification.show(requireActivity(), msg)
                        }
                    }
                }
            }
        })

        viewModel.getLoading().observe(viewLifecycleOwner, Observer {
            if (it) {
                binding.progressBar.visibility = View.VISIBLE
            } else {
                isRequest = false
                if (isLoadMore) {
                    isLoadMore = false
                }
                binding.progressBar.visibility = View.GONE
            }
        })
    }

    private fun apiGetCriticsSuggest(current:Int = 0) {
        viewModel.apiGetCriticsSuggest(current)
    }

}