package dlhk.go.idn.ui.dlhk_service.component

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dlhk.go.idn.R
import dlhk.go.idn.databinding.DialogCreateDlhkServiceBinding
import dlhk.go.idn.databinding.DialogExitBinding
import dlhk.go.idn.databinding.DialogOptionServiceBinding
import dlhk.go.idn.models.DLHKService


class OptionDlhkServiceDialog : BottomSheetDialogFragment() {
    private lateinit var binding: DialogOptionServiceBinding
    var mListener: ItemClickListener? = null
    private lateinit var dlhkService: DLHKService

    fun setListener(listener: ItemClickListener) {
        mListener = listener
    }

    fun setService(service: DLHKService) {
        this.dlhkService = service
    }

    companion object {
        const val TAG = "ActionBottomDialog"
        fun newInstance() = OptionDlhkServiceDialog()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(requireContext()),
            R.layout.dialog_option_service,
            container,
            false
        )

        return binding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(DialogFragment.STYLE_NORMAL, R.style.DialogStyle)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init()
    }

    private fun init() {
        binding.tvTitle.text = dlhkService.name
        initListener()
    }

    private fun initListener() {
        binding.btClose.setOnClickListener {
            dismiss()
        }

        binding.btEdit.setOnClickListener {
           mListener?.onEdit(dlhkService)
        }

        binding.btDelete.setOnClickListener {
            mListener?.onDelete(dlhkService)
        }
    }

    interface ItemClickListener {
        fun onEdit(service: DLHKService)
        fun onDelete(service: DLHKService)
    }
}