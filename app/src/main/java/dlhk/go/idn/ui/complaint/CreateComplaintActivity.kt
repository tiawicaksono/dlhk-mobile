package dlhk.go.idn.ui.complaint

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.ActivityCreateComplaintBinding
import dlhk.go.idn.ui.app.MapsActivity
import dlhk.go.idn.ui.app.VideoPlayerActivity
import dlhk.go.idn.ui.complaint.component.ComplaintDetailViewModel
import dlhk.go.idn.utils.MediaUtils
import kotlinx.android.synthetic.main.activity_create_complaint.*
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

class CreateComplaintActivity : BaseActivity() {
    private lateinit var bind: ActivityCreateComplaintBinding
    private lateinit var viewModel: ComplaintDetailViewModel
    private var longitute: Double? = null
    private var latitute: Double? = null
    private var locationManager : LocationManager? = null
    private val locationListener: LocationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            longitute = location.longitude
            latitute = location.latitude
        }
        override fun onStatusChanged(provider: String, status: Int, extras: Bundle) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }

    private var tipe:String ? = ""
    private var action: String = ""
    private var image_uri: Uri? = null
    private lateinit var paramImage: MultipartBody.Part
    private var mediaPath: String? = null
    private var fileSelected: File? = null
    private var bitmap: Bitmap? = null
    private var fOut: FileOutputStream? = null
    private var paramLatLon: String? = ""

    companion object {
        const val ACTION_VIDEO = "report_by_video";
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = DataBindingUtil.setContentView(this, R.layout.activity_create_complaint)
        viewModel = ViewModelProvider(this).get(ComplaintDetailViewModel::class.java)
        bind.activity = this
        tipe = intent.getStringExtra("tipe")
        init()
    }

    private fun init() {
        changeStatusBar(bind.root, R.color.white)
        setToolbar(bind.toolbar, getString(R.string.buat_pengaduan), R.color.white)
        action = intent.extras?.getString("action","") ?: ""
        permissionLocation()
        setView()
    }

    private fun getCurrentLocation() {
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager?
        try {
            locationManager?.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0L, 0f, locationListener)
        } catch(ex: SecurityException) {
            Log.d("myTag", "Security Exception, no location available")
        }
    }

    private fun permissionLocation(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_DENIED){
                val permission = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
                requestPermissions(permission, ProtocolCode.PERMISSION_LOCATION_CODE)
            } else getCurrentLocation()
        } else getCurrentLocation()
    }

    fun permissionCamera() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
            if (checkSelfPermission(Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_DENIED ){
                val permission = arrayOf(Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                requestPermissions(permission, ProtocolCode.PERMISSION_CODE)
            } else openCamera()
        } else openCamera()
    }

    fun storagePermission () {
        Log.d("VIDEO ACTION", action)
        val permissions = arrayOf(
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
            if (!Permission.hasPermissions(this, permissions.toString())) {
                ActivityCompat.requestPermissions(this, permissions, ProtocolCode.PERMISSION_STORAGE_CODE);
            } else {
                Log.d("VIDEO ACTION 1", action)
                if (action == ACTION_VIDEO) {
                    Log.d("VIDEO", "CHOOSE VIDEO")
                    openGalleryForVideo()
                } else  {
                    openGalleryForImage()
                }
            }
        } else {
            Log.d("VIDEO ACTION 2", action)
            if (action == ACTION_VIDEO) {
                openGalleryForVideo()
            } else  {
                openGalleryForImage()
            }
        }
    }

    private fun setView(){
        Log.v("ACTION", action)
        if (action == ACTION_VIDEO) {
            setActionVideo()
        }
    }

    private fun setActionVideo() {
        bind.btnKamera.visibility = View.GONE
        bind.lblLampiran.text = getString(R.string.lbl_proof_attachment_video)
        bind.btDeleteAttachment.text = getString(R.string.btn_delete_video)
        bind.lblCamera.text = getString(R.string.btn_record_video_camera)
        bind.lblStorage.text = getString(R.string.btn_take_video_storage)
//        bind.progressBar.rlProgressBar.visibility = View.VISIBLE
//        bind.progressBar.message.text = "Mohon tunggu, Sedang mempersiapkan kamera..."
//        Handler().postDelayed({
//            takeVideo()
//            bind.progressBar.rlProgressBar.visibility = View.GONE
//            bind.progressBar.message.text=getString(R.string.mohon_tunggu)}, 2000)
    }

    private fun takeVideo() {
        Intent(MediaStore.ACTION_VIDEO_CAPTURE).also { takeVideoIntent ->
            takeVideoIntent.resolveActivity(packageManager)?.also {
                startActivityForResult(takeVideoIntent, ProtocolCode.REQUEST_TAKE_VIDEO)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    fun validation() {
        if (bind.etLokasi.text.isNullOrEmpty()) {
            bind.etLokasi.error = getString(R.string.silakan_isi_lokasi)
            ToastNotification.show(this@CreateComplaintActivity,
                getString(R.string.silakan_isi_lokasi))
        } else {
            if (bind.tvAlamat.text.isNullOrEmpty()) {
                bind.tvAlamat.error = getString(R.string.silakan_isi_alamat_lengkap)
                ToastNotification.show(this@CreateComplaintActivity,
                    getString(R.string.silakan_isi_alamat_lengkap))
            }  else {
                if (bind.etPengaduan.text.isNullOrEmpty()) {
                    bind.etPengaduan.error = getString(R.string.silakan_isi_pengaduan)
                    ToastNotification.show(this@CreateComplaintActivity,
                        getString(R.string.silakan_isi_pengaduan))
                } else {
                    if (action == ACTION_VIDEO) {
                        if (bind.containerResultVideo.visibility == View.GONE) {
                        ToastNotification.show(this@CreateComplaintActivity,
                            getString(R.string.silakan_lampirkan_video))
                        } else {
                            apiSendComplaint()
                        }
                    } else {
                        if (bind.llGambar.visibility == View.GONE) {
                        ToastNotification.show(this@CreateComplaintActivity,
                            getString(R.string.silakan_muat_gambar))
                        } else {
                            apiSendComplaint()
                        }
                    }

                }
            }
        }
    }

    fun btDeleteAttachment() {
        bind.containerButtonAttach.visibility = View.VISIBLE
        bind.btDeleteAttachment.visibility = View.GONE
        bind.llGambar.visibility = View.GONE
        bind.containerResultVideo.visibility = View.GONE
    }

    fun toMaps(){
        if (InternetConnection.checkConnection(this@CreateComplaintActivity)) {
            val intent = Intent(this@CreateComplaintActivity, MapsActivity::class.java)
            intent.putExtra("longitute", longitute)
            intent.putExtra("latitute", latitute)
            startActivityForResult(intent, ProtocolCode.GET_LOCATION)
        } else Alert.noConnectionDialog(this@CreateComplaintActivity)
    }

    private fun openGalleryForImage() {
        val getIntent = Intent(Intent.ACTION_GET_CONTENT)
        getIntent.type = "image/*"

        val pickIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickIntent.type = "image/*"

        val chooserIntent = Intent.createChooser(pickIntent, getString(R.string.pilih_gambar))
        startActivityForResult(chooserIntent, ProtocolCode.IMAGE_GALERY_CODE)
    }

    private fun openGalleryForVideo() {
        val getIntent = Intent(Intent.ACTION_GET_CONTENT)
        getIntent.type = "video/*"

        val pickIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickIntent.type = "video/*"

        val chooserIntent = Intent.createChooser(pickIntent, getString(R.string.pilih_video))
        startActivityForResult(chooserIntent, ProtocolCode.VIDEO_GALLERY_CODE)
    }

    private fun takePicture() {
        val values = ContentValues()
        values.put(MediaStore.Images.Media.TITLE, "New Picture")
        values.put(MediaStore.Images.Media.DESCRIPTION, "From the Camera")
        image_uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        //camera intent
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, image_uri)
        startActivityForResult(cameraIntent, ProtocolCode.IMAGE_CAPTURE_CODE)
    }


    private fun openCamera() {
        if (action == ACTION_VIDEO) {
            takeVideo()
        } else {
            takePicture()
        }
    }

    fun playVideo() {
        val intent = Intent(this, VideoPlayerActivity::class.java)
        intent.putExtra("url", viewModel.getVideoUri())
        startActivity(intent)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        //called when user presses ALLOW or DENY from Permission Request Popup
        when(requestCode){
            ProtocolCode.PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                    openCamera()
                } else{
                    ToastNotification.show(this@CreateComplaintActivity, "Permission denied")
                }
            }
            ProtocolCode.PERMISSION_LOCATION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                    getCurrentLocation()
                } else{
                    ToastNotification.show(this@CreateComplaintActivity, "Permission denied")
                }
            }
            ProtocolCode.PERMISSION_STORAGE_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                    if (action == ACTION_VIDEO) {
                        openGalleryForVideo()
                    } else {
                        openGalleryForImage()
                    }

                } else{
                    ToastNotification.show(this@CreateComplaintActivity, "Permission denied")
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ProtocolCode.GET_LOCATION) {
            if (resultCode == ProtocolCode.GET_LOCATION_SUCCESS){
                if (data != null) {
                    longitute = data.getDoubleExtra("longitude", 0.0)
                    latitute = data.getDoubleExtra("latitude", 0.0)
                    bind.tvAlamat.setText(data.getStringExtra("address"))
                    paramLatLon = latitute.toString()+"@"+longitute.toString()
                }
            }
        } else if (requestCode == ProtocolCode.IMAGE_CAPTURE_CODE) {
            if (resultCode == Activity.RESULT_OK){
                bind.llGambar.visibility = View.VISIBLE
                if (bind.pbLoadImg.visibility == View.GONE){
                    bind.pbLoadImg.visibility = View.VISIBLE
                    bind.msgLoadImg.visibility = View.VISIBLE
                    bind.containerButtonAttach.visibility = View.GONE
                    bind.btDeleteAttachment.visibility = View.VISIBLE
                    Handler().postDelayed({
                        val bitmaptmp =
                            MediaStore.Images.Media.getBitmap(this.contentResolver, image_uri)
                        val f =  MediaUtils.savebitmap(bitmaptmp!!)
                        f?.let {
                            bind.image.setImageURI(image_uri)
                            val options = BitmapFactory.Options()
                            options.inPreferredConfig = Bitmap.Config.RGB_565
                            try {
                                bitmap = BitmapFactory.decodeStream(
                                    FileInputStream(it), null,
                                    options
                                )
                                val out = Bitmap.createScaledBitmap(bitmap!!, 300, 300, false)
                                fOut = FileOutputStream(it)
                                out.compress(Bitmap.CompressFormat.JPEG, 100, fOut)
                                fOut!!.flush()
                                fOut!!.close()
                                bitmap!!.recycle()
                                out.recycle()
                            } catch (e: IOException) {
                                e.printStackTrace()
                                return@let
                            }
                            bind.pbLoadImg.visibility = View.GONE
                            bind.msgLoadImg.visibility = View.GONE
                            val requestBody = RequestBody.create(MediaType.parse("multipart"), it)
                            paramImage = MultipartBody.Part.createFormData("file",it.name,requestBody)
                        }
                    },500)
                }
            }
        } else if (requestCode == ProtocolCode.IMAGE_GALERY_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                bind.llGambar.visibility = View.VISIBLE
                bind.containerButtonAttach.visibility = View.GONE
                bind.btDeleteAttachment.visibility = View.VISIBLE
                bind.image.setImageURI(data?.data)
                setMultiPartImage(data?.data!!)
            }
        }else if (requestCode == ProtocolCode.VIDEO_GALLERY_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                bind.containerResultVideo.visibility = View.VISIBLE
                bind.containerButtonAttach.visibility = View.GONE
                bind.btDeleteAttachment.visibility = View.VISIBLE
                bind.videoView.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.bg_play_video))
                setMultiPartImage(data?.data!!)
            }
        } else if (requestCode == ProtocolCode.REQUEST_TAKE_VIDEO) {
            if (resultCode == RESULT_OK) {
                val videoUri: Uri? = data?.data
                videoUri?.let {
                    bind.containerButtonAttach.visibility = View.GONE
                    bind.btDeleteAttachment.visibility = View.VISIBLE
                    bind.containerResultVideo.visibility = View.VISIBLE
                    it.path?.let { p ->
//                        bind.tvVideoName.text = File(p).name
//                        val requestBody = RequestBody.create(MediaType.parse("multipart"), it)
//                        paramImage = MultipartBody.Part.createFormData("file",p.name,requestBody)
                    }
                } ?: println("MASUK VIDEO NULL")
            }
        }
    }

    private fun setMultiPartImage(uri: Uri) {
        viewModel.setVideoUri(uri.toString())
        val filePathColumn = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = contentResolver.query(
            uri!!,
            filePathColumn, null, null, null)
        cursor!!.moveToFirst()

        val columnIndex = cursor.getColumnIndex(filePathColumn[0])
        mediaPath = cursor.getString(columnIndex)
        cursor.close()
        fileSelected = File(mediaPath)
        val requestBody = RequestBody.create(MediaType.parse("multipart"), File(mediaPath))
        paramImage = MultipartBody.Part.createFormData("file",File(mediaPath)?.name,requestBody)
    }

    private fun laporanSukses() {
        val intent = Intent(this@CreateComplaintActivity, ComplaintSuccessActivity::class.java)
        startActivity(intent)
    }

    /*
    * API
    * */

    private fun apiSendComplaint(){
        if (InternetConnection.checkConnection(this@CreateComplaintActivity)){
            bind.progressBar.rlProgressBar.visibility = View.VISIBLE
            val postRepository = Repository.create()
            postRepository.createReport(
                RequestBody.create(MediaType.parse("text/plain"), SessionManager.getToken(this@CreateComplaintActivity).toString()),
                RequestBody.create(MediaType.parse("text/plain"), MUser?.id.toString()),
                RequestBody.create(MediaType.parse("text/plain"), bind.etLokasi.text.toString()),
                RequestBody.create(MediaType.parse("text/plain"), bind.tvAlamat.text.toString()),
                RequestBody.create(MediaType.parse("text/plain"), bind.etPengaduan.text.toString()),
                RequestBody.create(MediaType.parse("text/plain"), paramLatLon.toString()),
                paramImage)
                .enqueue(object : Callback<JsonObject> {

                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        bind.progressBar.rlProgressBar.visibility = View.GONE
                        ToastNotification.show(this@CreateComplaintActivity,
                            getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        bind.progressBar.rlProgressBar.visibility = View.GONE
                        Log.v("RESPONSE", response.body().toString())
                        if (response.isSuccessful){
                            val applicationSystem = Gson().fromJson(response.body()?.get("applicationSystem")?.toString(),
                                ApplicationSystem::class.java)
                            if (applicationSystem!=null){
                                if (applicationSystem.code == ResponseStatus.SUCCESS){
                                    laporanSukses()
                                    finish()
                                } else ToastNotification.show(this@CreateComplaintActivity,
                                    applicationSystem.message)
                            }
                        } else {  Log.e("GET_GROUP_ERR", response.message()) }
                    }
                })
        } else Alert.noConnectionDialog(this@CreateComplaintActivity)
    }
}