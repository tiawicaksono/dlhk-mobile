package dlhk.go.idn.ui.park.admin.component

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dlhk.go.idn.R
import dlhk.go.idn.databinding.DialogOptionParkBinding


class OptionParkDialog : BottomSheetDialogFragment() {
    private lateinit var binding: DialogOptionParkBinding
    private lateinit var listener: ItemClickListener
    private var title: String = ""

    companion object {
        const val TAG = "ActionBottomDialog"
        fun newInstance() = OptionParkDialog()

    }

    fun setTitle(title: String) {
        this.title = title
    }

    public fun setListener(listener: ItemClickListener) {
        this.listener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(requireContext()),
            R.layout.dialog_option_park,
            container,
            false
        )
        binding.context = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init()
    }

    fun init() {
     binding.tvTitle.text = title
    }

    fun closeClicked() {
        dismiss()
    }

    fun editClicked() {
        listener.onEdit()
    }

    fun deleteClicked() {
        listener.onDelete()
    }

    interface ItemClickListener {
        fun onEdit()
        fun onDelete()
    }
}