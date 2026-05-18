package dlhk.go.idn.helpers

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dlhk.go.idn.R
import dlhk.go.idn.databinding.DialogInfoBinding


class InfoDialogFragment : BottomSheetDialogFragment() {
    private lateinit var binding: DialogInfoBinding
    public var mListener: ItemClickListener? = null

    companion object {
        const val TAG = "ActionBottomDialog"
        const val PARAM_TITLE = "title"
        const val PARAM_SUB_TITLE = "subtitle"
        fun newInstance(title: String, subTitle: String) = InfoDialogFragment().apply {
            arguments =
                Bundle().apply {
                    putString(PARAM_TITLE, title)
                    putString(PARAM_SUB_TITLE, subTitle)
                }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(requireContext()),
            R.layout.dialog_info,
            container,
            false
        )
        binding.context = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        arguments?.let {
            if (it.containsKey(PARAM_TITLE)) {
                binding.tvTitle.text = it.getString(PARAM_TITLE)
            }
            if (it.containsKey(PARAM_SUB_TITLE)) {
                binding.tvSubTitle.text = it.getString(PARAM_SUB_TITLE)
            }
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mListener = if (context is ItemClickListener) {
            context
        } else {
            throw RuntimeException("$context must implement ItemClickListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }

    fun okClick() {
        mListener?.onOkClick()
        dismiss()
    }

    interface ItemClickListener {
        fun onOkClick()
    }
}