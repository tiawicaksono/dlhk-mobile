package dlhk.go.idn.ui.survey.admin.question

import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import dlhk.go.idn.R

class SurveyQuestionFragment : Fragment() {

    companion object {
        fun newInstance() = SurveyQuestionFragment()
    }

    private lateinit var viewModel: SurveyQuestionViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.survey_question_fragment, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(SurveyQuestionViewModel::class.java)
        // TODO: Use the ViewModel
    }

}