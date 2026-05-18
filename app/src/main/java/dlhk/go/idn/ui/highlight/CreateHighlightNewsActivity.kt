package dlhk.go.idn.ui.highlight

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import androidx.core.app.ActivityCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.Permission
import dlhk.go.idn.configs.ProtocolCode
import dlhk.go.idn.databinding.ActivityCreateHighlightNewsBinding
import dlhk.go.idn.models.Highlight
import dlhk.go.idn.ui.highlight.component.HighlightNewsViewModel
import kotlinx.android.synthetic.main.activity_create_complaint.*
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File

class CreateHighlightNewsActivity : BaseActivity() {
    private lateinit var binding: ActivityCreateHighlightNewsBinding
    private lateinit var viewModel: HighlightNewsViewModel

    private var paramImage: MultipartBody.Part? = null
    private var mediaPath: String? = null
    private var fileSelected: File? = null
    private var bitmap: Bitmap? = null

    private var editMode = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_create_highlight_news)
        viewModel = ViewModelProvider(this).get(HighlightNewsViewModel::class.java)
        viewModel.setActivity(this)
        init()
    }

    private fun init() {
        initIntent()
        initToolbar()
        actionButton()
        setObserve()
    }

    private fun initToolbar() {
        if (editMode)
            setToolbar(getString(R.string.title_edit_highlight_info))
        else
            setToolbar(getString(R.string.title_create_highlight_info))
    }

    private fun initIntent() {
        intent.extras?.let { it ->
            if (it.containsKey("info")) {
                viewModel.setHighlight(Gson().fromJson(it.getString("info"), Highlight::class.java))
                editMode = true

                binding.lblAttachment.visibility = View.GONE
                binding.containerAttachment.visibility = View.GONE
                binding.lblShare.text = getString(R.string.button_save)
                viewModel.getHighlight().link.let { link ->
                    binding.etLink.setText(link)
                }
            }
        }
    }

    private fun actionButton() {
        binding.btChooseImg.setOnClickListener { storagePermission() }
        binding.btShare.setOnClickListener {
            if (binding.etLink.text.toString().isEmpty()) {
                ToastNotification.show(this,
                    getString(R.string.msg_title_empty))
            } else {
                if (editMode) {
                    apiEditHighlight(viewModel.getHighlight().id)
                } else {
                    paramImage?.let {
                        apiCreateHighlight()
                    }?: ToastNotification.show(this ,getString(R.string.msg_choose_image_please))
                }
            }
        }
    }

    private fun storagePermission () {
        val permissions = arrayOf(
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
            if (!Permission.hasPermissions(this, permissions.toString())) {
                ActivityCompat.requestPermissions(this, permissions, ProtocolCode.PERMISSION_STORAGE_CODE)
            } else openGalleryForImage()
        } else openGalleryForImage()
    }

    private fun openGalleryForImage() {
        val getIntent = Intent(Intent.ACTION_GET_CONTENT)
        getIntent.type = "image/*"

        val pickIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickIntent.type = "image/*"

        val chooserIntent = Intent.createChooser(pickIntent, getString(R.string.pilih_gambar))
        startActivityForResult(chooserIntent, ProtocolCode.IMAGE_GALERY_CODE)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        when(requestCode){
            ProtocolCode.PERMISSION_STORAGE_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                    openGalleryForImage()
                } else{
                    ToastNotification.show(this, "Permission denied")
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ProtocolCode.IMAGE_GALERY_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                image.setImageURI(data?.data)
                binding.btChooseImg.text = getString(R.string.lbl_change_image)
                setMultiPartImage(data?.data!!)
            }
        }
    }

    private fun setMultiPartImage(uri: Uri) {
        val filePathColumn = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = contentResolver.query(
            uri,
            filePathColumn, null, null, null)
        cursor!!.moveToFirst()

        val columnIndex = cursor.getColumnIndex(filePathColumn[0])
        mediaPath = cursor.getString(columnIndex)
        cursor.close()
        fileSelected = File(mediaPath)
        val requestBody = RequestBody.create(MediaType.parse("multipart"), File(mediaPath))
        paramImage = MultipartBody.Part.createFormData("cover", File(mediaPath).name,requestBody)
    }

    /**
     * Api
     * */

    private fun setObserve() {
        viewModel.getLoading().observe(this, Observer {
            if (it) binding.progressBar.visibility = View.VISIBLE
            else binding.progressBar.visibility = View.GONE
        })
        viewModel.getReqCreate().observe(this, Observer {
            if (it) {
                Snackbar.make(binding.container, getString(R.string.msg_create_highlight_successfully), Snackbar.LENGTH_SHORT).show()
                setResult(ProtocolCode.RESULT_CODE)
                finish()
            }
        })

        viewModel.getReqEdit().observe(this, Observer {
            if (it) {
                Snackbar.make(binding.container, getString(R.string.msg_edit_highlight_successfully), Snackbar.LENGTH_SHORT).show()
                setResult(ProtocolCode.RESULT_CODE)
                finish()
            }
        })
    }

    private fun apiCreateHighlight() {
        paramImage?.let { viewModel.apiCreateHighlight(binding.etLink.text.toString(), it) }
    }

    private fun apiEditHighlight(id: Int) {
        val highlight = 1
        viewModel.apiEditHighlight(id, highlight, binding.etLink.text.toString())
    }
}