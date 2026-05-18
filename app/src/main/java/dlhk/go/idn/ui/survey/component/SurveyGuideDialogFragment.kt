package dlhk.go.idn.ui.survey.component

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dlhk.go.idn.R
import dlhk.go.idn.databinding.DialogSurveyGuideBinding


class SurveyGuideDialogFragment : BottomSheetDialogFragment() {
    private lateinit var binding: DialogSurveyGuideBinding

    companion object {
        const val TAG = "ActionBottomDialog"
        fun newInstance() = SurveyGuideDialogFragment()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(requireContext()),
            R.layout.dialog_survey_guide,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btClose.setOnClickListener {
            dismiss()
        }
    }


}