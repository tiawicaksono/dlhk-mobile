package dlhk.go.idn.ui.survey.component

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import dlhk.go.idn.R
import dlhk.go.idn.databinding.DialogSuccessFillSurveyBinding
import kotlinx.android.synthetic.main.dialog_success_fill_survey.view.*

class SurveySuccessDialog: DialogFragment() {
    private lateinit var binding: DialogSuccessFillSurveyBinding
    private lateinit var mListener: SurveyListener

    fun setListener(mListener: SurveyListener) {
        this.mListener = mListener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.dialog_success_fill_survey, container, false)
    }

    override fun onStart() {
        super.onStart()
        val width = (resources.displayMetrics.widthPixels * 0.85).toInt()
        val height = (resources.displayMetrics.heightPixels * 0.40).toInt()
        dialog!!.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
    }

    private fun init(view: View) {
        view.btOkay.setOnClickListener {
            mListener.onOk()
        }
    }

    interface SurveyListener {
        fun onOk()
    }

}