package dlhk.go.idn.ui.information

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.squareup.picasso.Picasso
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.models.Information
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class CreateInformationActivity : BaseActivity() {
    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var image: ImageView
    private lateinit var btChooseImg: TextView
    private lateinit var btShare: TextView
    private lateinit var rlProgressBar: RelativeLayout

    private var paramImage: MultipartBody.Part? = null
    private var mediaPath: String? = null
    private var fileSelected: File? = null
    private var bitmap: Bitmap? = null

    private var editMode = false
    private var info: Information? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_information)
        supportActionBar?.title = getString(R.string.title_create_information)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        initView()
    }

    private fun initView() {
        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        image = findViewById(R.id.image)
        btChooseImg = findViewById(R.id.btChooseImg)
        btShare = findViewById(R.id.btShare)
        rlProgressBar = findViewById(R.id.rlProgressBar)

        intent?.extras?.let {
            editMode = it.getBoolean("editMode")
            if (editMode) {
                info = Gson().fromJson(it.getString("data"), Information::class.java)
                setViewEditInfo()
            }
        }
        actionButton()
    }

    private fun setViewEditInfo() {
        supportActionBar?.title = getString(R.string.title_edit_information)
        btChooseImg.text = getString(R.string.lbl_change_image)
        btShare.text = getString(R.string.button_save)
        setEditInfo()
    }

    private fun setEditInfo() {
        info?.let {i ->
            i.judul.let { etTitle.setText(it) }
            i.deskripsi.let { etDescription.setText(it) }
            i.media.let {
                if (it.size > 0) {
                    Picasso.get().load(ApplicationConfig.BASE_MEDIA_URL + ApplicationConfig.MEDIA_NEWS + it[0].nama)
                        .placeholder(R.drawable.placeholder_img).fit().centerCrop().into(image)
                }
            }
        }
    }

    private fun actionButton() {
        btChooseImg.setOnClickListener { storagePermission() }
        btShare.setOnClickListener {
            if (etTitle.text.toString().isEmpty()) {
                ToastNotification.show(this@CreateInformationActivity,
                    getString(R.string.msg_title_empty))
            } else {
                if (etDescription.text.toString().isEmpty()) {
                    ToastNotification.show(this@CreateInformationActivity,
                        getString(R.string.msg_description_empty))
                } else {
                    if (editMode) {
                        apiEditInfo(info?.id.toString())
                    } else {
                        paramImage?.let {
                            apiCreateInfo(it)
                        }?: ToastNotification.show(this@CreateInformationActivity,getString(R.string.msg_choose_image_please))
                    }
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
                    ToastNotification.show(this@CreateInformationActivity, "Permission denied")
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ProtocolCode.IMAGE_GALERY_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                image.setImageURI(data?.data)
                btChooseImg.text = getString(R.string.lbl_change_image)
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

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    /*
    * API
    * */

    private fun apiCreateInfo(pImage: MultipartBody.Part){
        if (InternetConnection.checkConnection(this@CreateInformationActivity)){
            rlProgressBar.visibility = View.VISIBLE
            val postRepository = Repository.create()
            postRepository.createInfo(
                RequestBody.create(MediaType.parse("text/plain"), SessionManager.getToken(this@CreateInformationActivity).toString()),
                RequestBody.create(MediaType.parse("text/plain"), etTitle.text.toString()),
                RequestBody.create(MediaType.parse("text/plain"), etDescription.text.toString()),
                pImage)
                .enqueue(object : Callback<JsonObject> {

                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        rlProgressBar.visibility = View.GONE
                        ToastNotification.show(this@CreateInformationActivity,
                            getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        rlProgressBar.visibility = View.GONE
                        Log.v("RESPONSE", response.body().toString())
                        if (response.isSuccessful){
                            val applicationSystem = Gson().fromJson(response.body()?.get("applicationSystem")?.toString(),
                                ApplicationSystem::class.java)
                            if (applicationSystem!=null){
                                if (applicationSystem.code == ResponseStatus.SUCCESS){
                                    setResult(ProtocolCode.RESULT_CODE)
                                    finish()
                                } else ToastNotification.show(this@CreateInformationActivity,
                                    applicationSystem.message)
                            }
                        } else {  Log.e("GET_GROUP_ERR", response.message()) }
                    }
                })
        } else Alert.noConnectionDialog(this@CreateInformationActivity)
    }

    private fun apiEditInfo(id: String){
        if (InternetConnection.checkConnection(this@CreateInformationActivity)){
            rlProgressBar.visibility = View.VISIBLE
            val postRepository = Repository.create()
            postRepository.editInfo(
                RequestBody.create(MediaType.parse("text/plain"), SessionManager.getToken(this@CreateInformationActivity).toString()),
                RequestBody.create(MediaType.parse("text/plain"), id),
                RequestBody.create(MediaType.parse("text/plain"), etTitle.text.toString()),
                RequestBody.create(MediaType.parse("text/plain"), etDescription.text.toString()),
                paramImage)
                .enqueue(object : Callback<JsonObject> {

                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        rlProgressBar.visibility = View.GONE
                        ToastNotification.show(this@CreateInformationActivity,
                            getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        rlProgressBar.visibility = View.GONE
                        Log.v("RESPONSE", response.body().toString())
                        if (response.isSuccessful){
                            val applicationSystem = Gson().fromJson(response.body()?.get("applicationSystem")?.toString(),
                                ApplicationSystem::class.java)
                            if (applicationSystem!=null){
                                if (applicationSystem.code == ResponseStatus.SUCCESS){
                                    setResult(ProtocolCode.RESULT_CODE)
                                    finish()
                                } else ToastNotification.show(this@CreateInformationActivity,
                                    applicationSystem.message)
                            }
                        } else {  Log.e("GET_GROUP_ERR", response.message()) }
                    }
                })
        } else Alert.noConnectionDialog(this@CreateInformationActivity)
    }
}