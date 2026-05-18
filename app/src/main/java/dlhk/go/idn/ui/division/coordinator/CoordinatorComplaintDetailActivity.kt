package dlhk.go.idn.ui.division.coordinator

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.squareup.picasso.Picasso
import com.stfalcon.imageviewer.StfalconImageViewer
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.ActivityDetailDivisionComplaintBinding
import dlhk.go.idn.helpers.Keyboard
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.models.DataPengaduan
import dlhk.go.idn.models.Division
import dlhk.go.idn.models.Photos
import dlhk.go.idn.ui.app.VideoPlayerActivity
import dlhk.go.idn.ui.division.coordinator.component.CoordinatorActivityViewModel
import dlhk.go.idn.utils.DateUtils
import dlhk.go.idn.utils.MediaUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

class CoordinatorComplaintDetailActivity : BaseActivity() {
    private lateinit var bind: ActivityDetailDivisionComplaintBinding
    private lateinit var vm: CoordinatorActivityViewModel
    private var mBottomSheetBehavior: BottomSheetBehavior<View?>? = null
    var dataPengaduan: ComplaintItems? = null
    private var canPickDate: Boolean? = false
    private var from: String? = ""
    private var paramDeadline: String? = ""
    private var actionApiCancel: Boolean? = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = DataBindingUtil.setContentView(this, R.layout.activity_detail_division_complaint)
        bind.activity = this
        vm = ViewModelProvider(this).get(CoordinatorActivityViewModel::class.java)
        setToolbar(getString(R.string.detail_pengaduan))
        from = intent.getStringExtra("from")
        dataPengaduan = Gson().fromJson(intent.getStringExtra("strDataPengaduan"), ComplaintItems::class.java)
        setView()
    }

    private fun setView() {
        configureBackdrop()
        setMedia()
        setText()
        switchDeadlineListener()
        setViewButtonActivityProcess()
    }

    private fun setMedia() {
        dataPengaduan?.media?.forEach {
            if (MediaUtils.isImage(it.extension)){
                vm.setExtension(it.extension)
                setImage(it.nama)
            } else if(MediaUtils.isVideo(it.extension)) {
                vm.setExtension(it.extension)
                setVideo(it.nama)
            }
        }
    }

    private fun setImage(fileName: String) {
        vm.setImgUrl(ApplicationConfig.BASE_MEDIA_URL + fileName)
        Picasso.get().load(vm.getImgUrl())
            .placeholder(R.drawable.placeholder_img).fit().centerCrop().into(bind.imageView)
    }

    private fun setVideo(fileName: String) {
        vm.setVideoUrl(ApplicationConfig.BASE_MEDIA_URL + fileName)
        bind.imageView.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.bg_play_video))
    }

    fun openMedia() {
        if (MediaUtils.isImage(vm.getExtension())){
            openImage()
        } else if(MediaUtils.isVideo(vm.getExtension())) {
            openVideo()
        }
    }

    fun openImage() {
        StfalconImageViewer.Builder<Photos>(this , listOf(Photos(vm.getImgUrl()))) { view, image ->
            Picasso.get().load(image.url).into(view)
        }.show()
    }

    private fun openVideo() {
        val intent = Intent(this, VideoPlayerActivity::class.java)
        intent.putExtra("url", vm.getVideoUrl())
        startActivity(intent)
    }

    private fun setText() {
        bind.tiket.text = dataPengaduan?.id
        when (dataPengaduan?.status) {
            DataPengaduan.STATUS_NEW -> {
                bind.status.setTextColor(ContextCompat.getColor(this@CoordinatorComplaintDetailActivity, R.color.colorPrimary))
                bind.status.text = getString(R.string.baru)
                bind.llDikerjakanOleh.visibility = View.GONE
                bind.llSampaiTanggal.visibility = View.GONE
                bind.dividerDikerjakanOleh.visibility = View.GONE
                bind.dividerDeadLine.visibility = View.GONE
            }
            DataPengaduan.STATUS_PROGRESS -> {
                bind.status.setTextColor(ContextCompat.getColor(this@CoordinatorComplaintDetailActivity, R.color.quantum_googred))
                bind.status.text = getString(R.string.sedang_diperbaiki)
            }
            DataPengaduan.STATUS_DONE -> {
                bind.status.setTextColor(ContextCompat.getColor(this@CoordinatorComplaintDetailActivity, R.color.dark))
                bind.status.text = getString(R.string.selesai_diperbaiki)
            }
        }

        dataPengaduan?.lokasi?.let { bind.tvLokasi.text = it }
        bind.tvLokasi.append(" ")
        dataPengaduan?.alamat?.let { bind.tvLokasi.append(dataPengaduan?.alamat) }
        bind.tvTanggalPengaduan.text = dataPengaduan?.created_at?.let { DateUtils.fullDateTime(it) }
        dataPengaduan?.user?.nama?.let { bind.tvNamaPengadu.text = it }
        dataPengaduan?.user?.no_telepon?.let { bind.tvHp.text = it }
        dataPengaduan?.user?.nik?.let { bind.tvNIk.text = it }
        bind.tvDikerjakanOleh.visibility = View.GONE
        dataPengaduan?.deadline?.let { bind.tvDeadline.text = it }
        dataPengaduan?.pengaduan?.let { bind.tvKeterangan.text = it }
    }

    fun pickDate() {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)
        val dpd = DatePickerDialog(this, DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
            paramDeadline = ""+(monthOfYear + 1)+"-"+dayOfMonth+"-"+year;
            bind.tvSetDeadline.text = "" + dayOfMonth + " " + DateUtils.month(month) + ", " + year
        }, year, month, day)
        dpd.setCancelable(false)
        dpd.setCanceledOnTouchOutside(false)
        if (canPickDate!!) dpd.show()

    }

    private fun switchDeadlineListener() {
        bind.switchSetDeadline.setOnCheckedChangeListener { compoundButton, isChecked ->
            canPickDate = isChecked
           if (isChecked){
               pickDate() }
           else { bind.tvSetDeadline.text = "" }
        }
    }

    private fun setViewButtonActivityProcess() {
        from?.let {
            when (from) {
                DivisionFragment.FROM_OPEN -> {
                    bind.buttonProcess.visibility = View.VISIBLE
                }
                DivisionFragment.FROM_PROCESS -> {
                    bind.rlDeadline.visibility = View.GONE
                    bind.dividerButton.visibility = View.GONE
                    bind.buttonFinish.visibility = View.VISIBLE
                    bind.buttonCancel.visibility = View.VISIBLE
                }
                DivisionFragment.FROM_DONE -> {
                    bind.rlDeadline.visibility = View.GONE
                    bind.dividerButton.visibility = View.GONE
                    bind.tvMessageFinished.visibility = View.VISIBLE
                }
            }
        }
    }

    fun buttonProcessClicked() {
        apiProcess()
    }

    fun buttonFinishClick() {

    }

    fun buttonCancelClicked() {
        apiBackToOpen()
    }

    override fun onSupportNavigateUp(): Boolean {
        hidePanelFromBack()
        return true
    }

    override fun onBackPressed() {
        hidePanelFromBack()
    }

    private fun hidePanelFromBack() {
        mBottomSheetBehavior?.let {
            if (it.state == BottomSheetBehavior.STATE_EXPANDED) {
                it.state = BottomSheetBehavior.STATE_COLLAPSED
            } else {
                super.onBackPressed()
            }
        } ?: super.onBackPressed()
    }

    fun hideFinishPanel(finish: Boolean) {
        mBottomSheetBehavior?.let {
            it.state = BottomSheetBehavior.STATE_COLLAPSED
        }
        Handler().postDelayed({
            bind.container.requestFocus()
            Keyboard.hide(this, bind.container)
            if (finish) {
                DivisionDoFragment.isCancelProcess = false
                setResult(ProtocolCode.RESULT_CODE)
                finish()
            }
        },300)
    }

    private fun configureBackdrop() {
        val fragment = supportFragmentManager.findFragmentById(R.id.filter_fragment)

        fragment?.let {
            it.view?.let { it1 ->
                BottomSheetBehavior.from(it1)?.let { bsb ->
                    bsb.state = BottomSheetBehavior.STATE_HIDDEN
                    bsb.isDraggable = false
                    bind.buttonFinish.setOnClickListener { bsb.state = BottomSheetBehavior.STATE_EXPANDED }
                    mBottomSheetBehavior = bsb
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ProtocolCode.REQUEST_CODE) {
            if (resultCode == ProtocolCode.RESULT_CODE) {
                finish()
            }
        }
    }

    /*
    * API
    * */

    private fun apiProcess(){
        if (InternetConnection.checkConnection(this@CoordinatorComplaintDetailActivity)){
            showProgressBar()
            val postRepository = Repository.create()

            postRepository.activityProcess(
                SessionManager.getToken(this@CoordinatorComplaintDetailActivity).toString(),
                dataPengaduan?.id!!,
                paramDeadline!!
            ).enqueue(object : Callback<JsonObject> {
                override fun onFailure(call: Call<JsonObject>, t: Throwable) { onFailure(t) }
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    onResponse(response, true)
                }
            })

        } else this@CoordinatorComplaintDetailActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun apiBackToOpen(){
        DivisionDoFragment.isCancelProcess = true
        if (InternetConnection.checkConnection(this@CoordinatorComplaintDetailActivity)){
            showProgressBar()
            val postRepository = Repository.create()
            postRepository.activityBackToOpen(
                SessionManager.getToken(this@CoordinatorComplaintDetailActivity).toString(),
                dataPengaduan?.id!!
            ).enqueue(object : Callback<JsonObject> {
                override fun onFailure(call: Call<JsonObject>, t: Throwable) { onFailure(t) }
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    onResponse(response, true)
                }
            })

        } else this@CoordinatorComplaintDetailActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun onFailure(t: Throwable) {
        Log.v("ERROR", t.message!!)
        hideProgressBar()
        ToastNotification.show(this@CoordinatorComplaintDetailActivity, getString(R.string.terjadi_kesalahan_coba_lagi))
    }
    private fun onResponse(response: Response<JsonObject>, isForward: Boolean) {
        hideProgressBar()
        if (response.isSuccessful){
            val result = Gson().fromJson(response.body(), Division::class.java)
            if (result?.applicationSystem!=null){
                if (result.applicationSystem?.code == ResponseStatus.SUCCESS){
                    ToastNotification.show(this@CoordinatorComplaintDetailActivity, result.applicationSystem?.message!!)
                    setResult(ProtocolCode.RESULT_CODE)
                    finish()
                }
            }
        } else {  Log.e("GET_GROUP_ERR", response.message()) }
    }

    private fun showProgressBar() { Transition.fadeIn(bind.spinKit, this) }
    private fun hideProgressBar() { Transition.fadeOut(bind.spinKit, this) }
}