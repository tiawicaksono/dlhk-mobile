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
import dlhk.go.idn.models.DLHKService


class CreateDlhkServiceDialog : BottomSheetDialogFragment() {
    private lateinit var binding: DialogCreateDlhkServiceBinding
    var mListener: ItemClickListener? = null
    private lateinit var dlhkService: DLHKService
    private var isEdit: Boolean = false

    fun setService(service: DLHKService) {
        this.dlhkService = service
    }
    fun setListener(listener: ItemClickListener) {
        mListener = listener
    }

    fun setIsEdit(isEdit: Boolean) {
        this.isEdit = isEdit
    }

    companion object {
        const val TAG = "ActionBottomDialog"
        fun newInstance() = CreateDlhkServiceDialog()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(requireContext()),
            R.layout.dialog_create_dlhk_service,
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
        if (isEdit) binding.tvTitleDialog.text = context?.getString(R.string.title_dialog_edit_service)
        binding.etServiceName.setText(dlhkService.name)
        binding.etServiceLink.setText(dlhkService.url)
        initListener()
    }

    private fun initListener() {
        binding.btClose.setOnClickListener {
            dismiss()
        }

        binding.btSave.setOnClickListener {
            dlhkService.name = binding.etServiceName.text.toString()
            dlhkService.url = binding.etServiceLink.text.toString()
            mListener?.onSave(dlhkService)
        }
    }

    interface ItemClickListener {
        fun onSave(service: DLHKService)
    }
}