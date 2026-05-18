package dlhk.go.idn.ui.division.coordinator

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.github.ybq.android.spinkit.SpinKitView
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.DivisionActivitiesResponse
import dlhk.go.idn.utils.DateUtils
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.util.*

class SetFinishComplaintFragment: Fragment(), View.OnClickListener {
    private var ctx: Context? = null
    private lateinit var title: TextView
    private lateinit var close: ImageButton
    private lateinit var rlDate: RelativeLayout
    private lateinit var tvDate: TextView
    private lateinit var etNote: EditText
    private lateinit var image: ImageView
    private lateinit var btChooseImg: TextView
    private lateinit var buttonSubmit: CardView
    private lateinit var loading: SpinKitView

    private val c = Calendar.getInstance()
    private val year = c.get(Calendar.YEAR)
    private val month = c.get(Calendar.MONTH)
    private val day = c.get(Calendar.DAY_OF_MONTH)
    private var paramDate: String? = ""
    private lateinit var paramImage: MultipartBody.Part
    private var mediaPath: String? = null
    private var fileSelected: File? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_set_finish_complaint, container, false)
        title = view.findViewById(R.id.title)
        title.setOnClickListener(this)
        close = view.findViewById(R.id.close)
        close.setOnClickListener(this)
        rlDate = view.findViewById(R.id.rlDate)
        rlDate.setOnClickListener(this)
        tvDate = view.findViewById(R.id.tvDate)
        etNote = view.findViewById(R.id.etNote)
        image = view.findViewById(R.id.image)
        btChooseImg = view.findViewById(R.id.btChooseImg)
        btChooseImg.setOnClickListener(this)
        buttonSubmit = view.findViewById(R.id.buttonSubmit)
        buttonSubmit.setOnClickListener(this)
        loading = view.findViewById(R.id.spin_kit)
        return view
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        ctx = context;
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        paramDate = ""+(month + 1)+"-"+day+"-"+year;
        val strMonth = DateUtils.month(month)
        tvDate.text = " $day $strMonth, $year"
    }

    private fun pickDate() {
        ctx?.let {
            val dpd = DatePickerDialog(ctx!!, DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                paramDate = ""+(monthOfYear + 1)+"-"+dayOfMonth+"-"+year;
                val strMonth = DateUtils.month(month)
                tvDate.text = " $dayOfMonth $strMonth, $year"
            }, year, month, day)
            dpd.setCancelable(false)
            dpd.setCanceledOnTouchOutside(false)
            dpd.show()
        }

    }

    // PICK PICTURE

    private fun storagePermission () {
        val permissions = arrayOf( Manifest.permission.WRITE_EXTERNAL_STORAGE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
            if (!Permission.hasPermissions(requireContext(), permissions.toString())) {
                requestPermissions( permissions, ProtocolCode.PERMISSION_STORAGE_CODE);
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
                    ToastNotification.show(requireActivity(), "Permission denied")
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
       if (requestCode == ProtocolCode.IMAGE_GALERY_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                data?.data.let {
                    image.setImageURI(data?.data)
                    btChooseImg.text = requireActivity().getString(R.string.lbl_change_image)
                    setMultiPartImage(data?.data!!)
                }
            }
        }
    }

    private fun setMultiPartImage(uri: Uri) {
        val filePathColumn = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = requireActivity().contentResolver.query(
            uri!!,
            filePathColumn, null, null, null)
        cursor!!.moveToFirst()

        val columnIndex = cursor.getColumnIndex(filePathColumn[0])
        mediaPath = cursor.getString(columnIndex)
        cursor.close()
        fileSelected = File(mediaPath)
        val requestBody = RequestBody.create(MediaType.parse("multipart"), File(mediaPath))
        paramImage = MultipartBody.Part.createFormData("file", File(mediaPath)?.name,requestBody)
    }

    override fun onClick(p0: View?) {
        when (p0) {
            close -> { (ctx as CoordinatorComplaintDetailActivity).hideFinishPanel(false) }
            rlDate -> { pickDate() }
            btChooseImg ->{
                storagePermission()}
            buttonSubmit -> {
                loading.visibility = View.VISIBLE
                Handler().postDelayed({
                    apiFinish()
                },1000)

            }
        }
    }

    /*
   * API
   * */

    private fun apiFinish(){
        if (InternetConnection.checkConnection(requireActivity())){
            showProgressBar()
            val postRepository = Repository.create()
            (ctx as CoordinatorComplaintDetailActivity).dataPengaduan?.id?.let { id ->
                paramDate?.let { date ->
                    postRepository.activityFinish(
                        RequestBody.create(MediaType.parse("text/plain"), SessionManager.getToken(requireActivity()).toString()),
                        RequestBody.create(MediaType.parse("text/plain"), id),
                        RequestBody.create(MediaType.parse("text/plain"), date),
                        RequestBody.create(MediaType.parse("text/plain"), etNote.text.toString()),
                        paramImage
                        )
                        .enqueue(object : Callback<JsonObject> {
                            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                                Log.v("ERROR", t.message!!)
                                hideProgressBar()
                                ToastNotification.show(requireActivity(), getString(R.string.terjadi_kesalahan_coba_lagi))
                            }

                            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                                hideProgressBar()
                                Log.v("RESPONSE", response.body().toString())
                                if (response.isSuccessful){
                                    val result = Gson().fromJson(response.body()?.toString(),
                                        DivisionActivitiesResponse::class.java)
                                    if (result.applicationSystem!=null){
                                        ToastNotification.show(requireActivity(), result?.applicationSystem?.message.toString())
                                        if (result.applicationSystem?.code == ResponseStatus.SUCCESS){
                                            (ctx as CoordinatorComplaintDetailActivity).hideFinishPanel(true)
                                        }
                                    }
                                } else {  Log.e("GET_GROUP_ERR", response.message()) }
                            }
                        })
                }
            }
        } else requireActivity().let { Alert.noConnectionDialog(it) }
    }

    private fun showProgressBar() { Transition.fadeIn(loading, requireContext()) }
    private fun hideProgressBar() { Transition.fadeOut(loading, requireContext()) }
}