package dlhk.go.idn.ui.app.component

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dlhk.go.idn.R
import dlhk.go.idn.databinding.DialogExitBinding


class ActionExitDialogFragment : BottomSheetDialogFragment() {
    private lateinit var binding: DialogExitBinding
    public var mListener: ItemClickListener? = null

    companion object {
        const val TAG = "ActionBottomDialog"
        fun newInstance() = ActionExitDialogFragment()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(requireContext()),
            R.layout.dialog_exit,
            container,
            false
        )
        binding.context = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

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

    fun exitClick() {
        mListener?.onExitClick()
        dismiss()
    }

    fun cancelClick() {
        dismiss()
    }

    interface ItemClickListener {
        fun onExitClick()
    }
}