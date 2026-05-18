package dlhk.go.idn.ui.survey.admin.result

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
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.databinding.SurveyResultFragmentBinding
import dlhk.go.idn.models.*
import dlhk.go.idn.ui.survey.admin.result.component.SurveyResultAdapter
import dlhk.go.idn.ui.survey.admin.result.component.SurveyResultViewModel

class SurveyResultFragment : Fragment() {
    private lateinit var binding: SurveyResultFragmentBinding
    private lateinit var surveyResultAdapter: SurveyResultAdapter
    private lateinit var result: SurveyResultList

    companion object {
        fun newInstance() = SurveyResultFragment()
    }

    private lateinit var viewModel: SurveyResultViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.survey_result_fragment, container, false)
        viewModel = ViewModelProvider(this).get(SurveyResultViewModel::class.java)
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
        apiSurveyResult()
    }

    private fun initResultList() {
        surveyResultAdapter = SurveyResultAdapter(viewModel.getSurveyResult())

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = surveyResultAdapter
        }
    }

    private fun setNoResult() {
        if (viewModel.getSurveyResult().isNotEmpty()) {
            binding.tvNoResult.visibility = View.GONE
        } else {
            binding.tvNoResult.visibility = View.VISIBLE
        }
    }

    /**
    * Api
    * */

    private fun setObserve() {
        viewModel.getLoading().observe(viewLifecycleOwner, Observer {
            if (it) {
                binding.progressBar.visibility = View.VISIBLE
            } else {
                binding.progressBar.visibility = View.GONE
            }
        })

        viewModel.getSuccess().observe(viewLifecycleOwner, Observer {
            if (it.isSuccessful) {
                result = Gson().fromJson(it.body().toString(), SurveyResultList::class.java)
                result.let { list ->
                    list.applicationSystem.let { applicationSystem ->
                        if (applicationSystem.code == ResponseStatus.SUCCESS){
                            list.data.let { a ->
                                viewModel.getSurveyResult().clear()
                                viewModel.getSurveyResult().addAll(a as MutableList<SurveyResult>)
                                surveyResultAdapter.notifyDataSetChanged()
                                setNoResult()
                            }
                        } else applicationSystem.message.let { msg ->
                            ToastNotification.show(requireActivity(), msg)
                        }
                    }
                }
            }
        })
    }

    private fun apiSurveyResult() {
        viewModel.apiSurveyResult()
    }

}