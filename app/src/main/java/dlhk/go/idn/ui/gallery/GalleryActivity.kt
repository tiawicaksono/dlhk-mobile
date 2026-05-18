package dlhk.go.idn.ui.gallery

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.RelativeLayout
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.squareup.picasso.Picasso
import com.stfalcon.imageviewer.StfalconImageViewer
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.models.Galeri
import dlhk.go.idn.models.GalleryList
import dlhk.go.idn.models.Photos
import dlhk.go.idn.ui.gallery.adapter.GaleriAdapter
import dlhk.go.idn.utils.Constants
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File


class GalleryActivity : BaseActivity() {
    private lateinit var rlProgressBar: RelativeLayout
    private lateinit var progressBarNext: ProgressBar
    private lateinit var recyclerView: RecyclerView
    private lateinit var btUpload: FloatingActionButton

    private var result: GalleryList? = null
    private var galeriList: MutableList<Galeri>? = mutableListOf()
    private var galeriAdapter: GaleriAdapter? = null
    private var gridLayoutManager: GridLayoutManager? = null
    private var isLoadMore = false
    private var isRequest = false

    private var paramImage: MultipartBody.Part? = null
    private var mediaPath: String? = null
    private var fileSelected: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_galeri)
        supportActionBar?.title = getString(R.string.galeri)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        initView()
    }

    private fun initView() {
        rlProgressBar = findViewById(R.id.rlProgressBar)
        progressBarNext = findViewById(R.id.progressBarNext)
        recyclerView = findViewById(R.id.rvGaleri)
        btUpload = findViewById(R.id.btUpload)
        MUser?.role?.let {
            if (it == Constants.ADMIN) btUpload.visibility = View.VISIBLE
            else btUpload.visibility = View.GONE
        }
        initRecyclerView()
        apiGetGallery(View.VISIBLE)
        actionButton()
    }

    private fun actionButton() {
        btUpload.setOnClickListener { storagePermission() }
    }

    private fun initRecyclerView(){
        if (galeriAdapter == null) {
            galeriAdapter = GaleriAdapter(
                galeriList!!,
                this@GalleryActivity,
                object : GalleryListener {
                    override fun onItemClick(gallery: Galeri) {
                        openPhotos(gallery)
                    }

                    override fun onDelete(gallery: Galeri) {
                        MUser?.role?.let {
                            when (it) {
                                Constants.ADMIN, Constants.SUPER_ADMIN -> {
                                    deleteConfirm(gallery.id.toString())
                                }
                            }
                        }
                    }
                }
            )
            gridLayoutManager = GridLayoutManager(this, 3)
            recyclerView.layoutManager = gridLayoutManager
            recyclerView.adapter = galeriAdapter
            recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener(){
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    val countItem = gridLayoutManager?.itemCount
                    val lastVisiblePosition = gridLayoutManager?.findLastCompletelyVisibleItemPosition()
                    val isLastPosition = countItem?.minus(1) == lastVisiblePosition

                    result?.data?.dataProvider?.total?.let { total ->
                        countItem?.let {
                            if (isLastPosition && it < total) {
                                isLoadMore = true
                                result?.data?.dataProvider?.next?.let { n ->
                                    if (n > -1){
                                        if (!isRequest){
                                            isRequest = false
                                            apiGetGallery(View.VISIBLE, n.toString())
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            })
        }
    }

    private fun openPhotos(gallery: Galeri) {
        gallery.let { g ->
            g.media.let {
                if (it.size > 0) {
                    StfalconImageViewer.Builder<Photos>(this , listOf(Photos(ApplicationConfig.BASE_MEDIA_URL+ it[0].nama))) { view, image ->
                        Picasso.get().load(image.url).into(view)
                    }.show()
                }
            }
        }
    }

    private fun deleteConfirm(id : String) {
        val builder = AlertDialog.Builder(this)
        builder.setMessage(getString(R.string.msg_you_want_to_delete_this_photo))
        builder.setPositiveButton(android.R.string.yes) { dialog, which ->
            apiDeleteImage(View.VISIBLE, id)
        }

        builder.setNegativeButton(android.R.string.no) { dialog, which ->
        }
        builder.show()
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
                    ToastNotification.show(this@GalleryActivity, "Permission denied")
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ProtocolCode.IMAGE_GALERY_CODE) {
            if (resultCode == Activity.RESULT_OK) {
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
        paramImage = MultipartBody.Part.createFormData("file", File(mediaPath).name,requestBody)
        apiUploadImage(View.VISIBLE)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    /*
    * API
    * */

    private fun apiGetGallery(visibility: Int, current: String? = "0"){
        if (InternetConnection.checkConnection(this@GalleryActivity)){
            if (isLoadMore) progressBarNext.visibility = View.VISIBLE
            else rlProgressBar.visibility = visibility
            val postRepository = Repository.create()
            current?.let {
                postRepository.galeri(
                    SessionManager.getToken(this@GalleryActivity).toString(),
                    it
                )
                    .enqueue(object : Callback<JsonObject> {
                        override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                            Log.v("ERROR", t.message!!)
                            isRequest = false
                            rlProgressBar.visibility = View.GONE
                            progressBarNext.visibility = View.GONE
                            ToastNotification.show(this@GalleryActivity,
                                getString(R.string.terjadi_kesalahan_coba_lagi))
                        }

                        override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                            isRequest = false
                            rlProgressBar.visibility = View.GONE
                            progressBarNext.visibility = View.GONE
                            Log.v("RESPONSE", response.body().toString())
                            if (response.isSuccessful){
                                result = Gson().fromJson(response.body()?.toString(), GalleryList::class.java)
                                result?.applicationSystem?.let { appSystem ->
                                    if (appSystem.code == ResponseStatus.SUCCESS){
                                        if (isLoadMore) {
                                            result?.data?.let { data ->
                                                data.attribute.let {
                                                    galeriList?.addAll(it)
                                                    galeriAdapter?.notifyDataSetChanged()
                                                }
                                            }
                                            isLoadMore = false
                                        } else {
                                            result?.data?.let { data ->
                                                data.attribute.let {
                                                    galeriList?.clear()
                                                    galeriList?.addAll(it)
                                                    galeriAdapter?.notifyDataSetChanged()
                                                }
                                            }
                                        }
                                    } else ToastNotification.show(this@GalleryActivity, appSystem.message)
                                }
                            } else {
                                isLoadMore = false
                                Log.e("GET_GROUP_ERR", response.message())
                            }
                        }
                    })
            }
        } else this@GalleryActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun apiUploadImage(visibility: Int){
        if (InternetConnection.checkConnection(this@GalleryActivity)){
            rlProgressBar.visibility = visibility
            val postRepository = Repository.create()
            postRepository.addImageGallery(
                RequestBody.create(MediaType.parse("text/plain"), SessionManager.getToken(this@GalleryActivity).toString()),
                RequestBody.create(MediaType.parse("text/plain"), MUser?.id.toString()),
                paramImage!!
            ).enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        rlProgressBar.visibility = View.GONE
                        ToastNotification.show(this@GalleryActivity,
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
                                    isLoadMore = false
                                    apiGetGallery(View.VISIBLE)
                                } else ToastNotification.show(this@GalleryActivity, applicationSystem.message)
                            }
                        } else {  Log.e("GET_GROUP_ERR", response.message()) }
                    }
                })
        } else this@GalleryActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun apiDeleteImage(visibility: Int, id: String){
        if (InternetConnection.checkConnection(this@GalleryActivity)){
            rlProgressBar.visibility = visibility
            val postRepository = Repository.create()
            postRepository.deleteGallery(
                SessionManager.getToken(this@GalleryActivity).toString(),
                id).enqueue(object : Callback<JsonObject> {
                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    Log.v("ERROR", t.message!!)
                    rlProgressBar.visibility = View.GONE
                    ToastNotification.show(this@GalleryActivity,
                        getString(R.string.terjadi_kesalahan_coba_lagi))
                }

                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    rlProgressBar.visibility = View.GONE
                    Log.v("RESPONSE", response.body().toString())
                    if (response.isSuccessful){
                        val applicationSystem = Gson().fromJson(response.body()?.get("applicationSystem")?.toString(),
                            ApplicationSystem::class.java)
                        if (applicationSystem!=null){
                            ToastNotification.show(this@GalleryActivity, applicationSystem.message)
                            if (applicationSystem.code == ResponseStatus.SUCCESS){
                                isLoadMore = false
                                apiGetGallery(View.VISIBLE)
                            }
                        }
                    } else {  Log.e("GET_ERR", response.message()) }
                }
            })
        } else this@GalleryActivity.let { Alert.noConnectionDialog(it) }
    }
}