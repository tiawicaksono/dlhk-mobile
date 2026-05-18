package dlhk.go.idn.ui.complaint

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dlhk.go.idn.R
import dlhk.go.idn.configs.ApplicationConfig
import dlhk.go.idn.databinding.DialogProofCompletedBinding
import dlhk.go.idn.utils.MediaUtils


class BottomSheetProofCompleted : BottomSheetDialogFragment() {
    private lateinit var binding: DialogProofCompletedBinding

    companion object {
        const val TAG = "ActionBottomDialog"
        const val PARAM_IMAGE_URL = "imageUrl"
        const val PARAM_NOTE = "note"
        fun newInstance(imageUrl: String, note: String) = BottomSheetProofCompleted().apply {
            arguments =
                Bundle().apply {
                    putString(PARAM_IMAGE_URL, imageUrl)
                    putString(PARAM_NOTE, note)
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
            R.layout.dialog_proof_completed,
            container,
            false
        )
        binding.context = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        arguments?.let {
            if (it.containsKey(PARAM_IMAGE_URL)) {
                val imgUrlReporter = it.getString(PARAM_IMAGE_URL)
                if (imgUrlReporter.isNullOrEmpty()){
                    binding.noImage.visibility = View.VISIBLE
                } else
                MediaUtils.showImage(ApplicationConfig.BASE_MEDIA_URL+imgUrlReporter, binding.imageProof) // complaint picture
            }
            if (it.containsKey(PARAM_NOTE)) {
                binding.tvNote.text = it.getString(PARAM_NOTE)
            }
        }
    }

    fun onClose() {
        dismiss()
    }
}