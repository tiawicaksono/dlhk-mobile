package dlhk.go.idn.ui.admin

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.cardview.widget.CardView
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
import dlhk.go.idn.component.ConfirmationDialog
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.ActivityDetailComplaintForAdminBinding
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.models.DataPengaduan
import dlhk.go.idn.models.Division
import dlhk.go.idn.models.Photos
import dlhk.go.idn.ui.admin.vm.ComplainDetailForAdminViewModel
import dlhk.go.idn.ui.app.VideoPlayerActivity
import dlhk.go.idn.ui.complaint.AcceptComplaintActivity
import dlhk.go.idn.utils.DateUtils
import dlhk.go.idn.utils.MediaUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ComplaintDetailForAdminActivity : BaseActivity() {
    private lateinit var bind: ActivityDetailComplaintForAdminBinding
    private lateinit var vm: ComplainDetailForAdminViewModel
    private var dataPengaduan: ComplaintItems? = null
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<CardView>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = DataBindingUtil.setContentView(this, R.layout.activity_detail_complaint_for_admin)
        bind.activity = this
        vm = ViewModelProvider(this).get(ComplainDetailForAdminViewModel::class.java)
        bind.vm = vm
        setToolbar(getString(R.string.detail_pengaduan))
        dataPengaduan = Gson().fromJson(intent.getStringExtra("strDataPengaduan"), ComplaintItems::class.java)
        vm.dataPengaduan = dataPengaduan
        setView()
    }

    private fun setView() {
        configureBackdrop()
        setViewAdmin()
        setMedia()
        setText()
    }

    private fun setViewAdmin()  {
        when (dataPengaduan?.status) {
            DataPengaduan.STATUS_NEW -> bind.llAction.visibility = View.VISIBLE
            else -> {
                bind.llAction.visibility = View.GONE
                when (dataPengaduan?.status) {
                    DataPengaduan.STATUS_ACCEPTED -> {
                        bind.status.text = "Pengaduan diterima dan telah diteruskan ke divisi "+ dataPengaduan?.division?.name}
                    DataPengaduan.STATUS_REJECTED -> {
                        bind.llRejected.visibility = View.VISIBLE
                        bind.status.text = "Pengaduan tidak diterima" }
                    DataPengaduan.STATUS_DONE -> {
                        bind.llDoneOrProgress.visibility = View.VISIBLE
                        bind.status.text = ""
                    }
                    DataPengaduan.STATUS_PROGRESS -> {
                        bind.llDoneOrProgress.visibility = View.VISIBLE
                        bind.status.text = ""
                        bind.tvMessageFinished.setBackgroundColor(ContextCompat.getColor(this, R.color.quantum_googblue))
                        bind.tvMessageFinished.text = getString(R.string.lbl_complaint_is_processing)
                    }
                }
            }
        }
    }



    private fun setMedia() {
        dataPengaduan?.media.let {
            var imgUrlReporter = ""
            var imgProofUrl = ""
            dataPengaduan?.media?.forEach {
                if ( it.id == dataPengaduan?.id_media_pengaduan) {
                    if (MediaUtils.isImage(it.extension)){
                        vm.setExtension(it.extension)
                        setImage(it.nama)
                    } else if(MediaUtils.isVideo(it.extension)) {
                        vm.setExtension(it.extension)
                        setVideo(it.nama)
                    }
                    imgUrlReporter = it.nama
                }else if (it.id == dataPengaduan?.id_media_selesai) {
                    bind.popup.msgNoProofImage.visibility = View.GONE
                    imgProofUrl = it.nama
                }
            }
//            MediaUtils.showImage(ApplicationConfig.BASE_MEDIA_URL+imgUrlReporter, bind.imageView) // complaint picture
            MediaUtils.showImage(ApplicationConfig.BASE_MEDIA_URL+imgProofUrl, bind.popup.proofImage) // done picture
        }
    }

    private fun setImage(fileName: String) {
        vm.setImgUrl(ApplicationConfig.BASE_MEDIA_URL+fileName)
        MediaUtils.showImage(ApplicationConfig.BASE_MEDIA_URL+fileName, bind.imageView) // complaint picture
    }

    private fun setVideo(fileName: String) {
        vm.setVideoUrl(ApplicationConfig.BASE_MEDIA_URL+fileName)
        bind.imageView.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.bg_play_video))
    }

    fun openMedia() {
        if (MediaUtils.isImage(vm.getExtension())) {
            openImage()
        } else if (MediaUtils.isVideo(vm.getExtension())) {
            openVideo()
        }
    }

    private fun openImage() {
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
        when (dataPengaduan?.status) {
            DataPengaduan.STATUS_NEW -> {
                bind.status.setTextColor(ContextCompat.getColor(this@ComplaintDetailForAdminActivity, R.color.colorPrimary))
                bind.status.text = getString(R.string.baru)
                bind.llDikerjakanOleh.visibility = View.GONE
                bind.llSampaiTanggal.visibility = View.GONE
                bind.dividerDikerjakanOleh.visibility = View.GONE
                bind.dividerDeadLine.visibility = View.GONE
            }
            DataPengaduan.STATUS_PROGRESS -> {
                bind.status.setTextColor(ContextCompat.getColor(this@ComplaintDetailForAdminActivity, R.color.quantum_googred))
                bind.status.text = getString(R.string.sedang_diperbaiki)

                // for setting view popup
                bind.popup.popupDoneBy.text = "Divisi :" + dataPengaduan?.division?.name + ", Koordinator: " + dataPengaduan?.done_by?.nama
                bind.popup.popupLblDeadline.text = getString(R.string.lbl_will_done_at)
                bind.popup.popupDoneDate.text = dataPengaduan?.deadline?.let {
                    DateUtils.formatFullDate( it )
                }
                bind.popup.popupLblNote.visibility = View.GONE
                bind.popup.lblProof.visibility = View.GONE
                bind.popup.rlProof.visibility = View.GONE
            }
            DataPengaduan.STATUS_DONE -> {
                bind.status.setTextColor(ContextCompat.getColor(this@ComplaintDetailForAdminActivity, R.color.dark))
                bind.status.text = getString(R.string.selesai_diperbaiki)

                // for setting view popup
                bind.popup.popupDoneBy.text = "Divisi :" + dataPengaduan?.division?.name + ", Koordinator: " + dataPengaduan?.done_by?.nama
                bind.popup.popupDoneDate.text = dataPengaduan?.finish_at?.let {
                    DateUtils.formatFullDate( it )
                }
                bind.popup.popupDoneNote.text = dataPengaduan?.finish_note
            }
            DataPengaduan.STATUS_REJECTED -> {
                if (dataPengaduan?.reject_note.isNullOrEmpty()) {
                    bind.rejectedNote.text = "-"
                } else bind.rejectedNote.text = dataPengaduan?.reject_note
            }
        }

        dataPengaduan?.reject_note?.let {
            setActivityStatusNote(it)
        }
    }

    private fun setActivityStatusNote(note: String) {
        bind.llActivityStatus.visibility = View.GONE// di hide dulu
        bind.tvActivityStatusNote.text = note
    }


    fun actionReject () {
        val cd = ConfirmationDialog.Builder(this@ComplaintDetailForAdminActivity,
            "Anda tidak menerima pengaduan ini ?"
            ,
            object : ConfirmationDialog.OnClickListener {
                override fun onNoClick() {
                }
                override fun onYesClick(note: String) {
                    apiReject(note)
                }
            }).build()
        cd.showPopWin(this@ComplaintDetailForAdminActivity)
    }

    fun actionAccept() {
        val intent = Intent(this@ComplaintDetailForAdminActivity, AcceptComplaintActivity::class.java)
        intent.putExtra("complaintId", dataPengaduan?.id)
        intent.putExtra("description", dataPengaduan?.pengaduan)
        startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
    }

    /*
    * DONE COMPLAINT
    * */

    private fun configureBackdrop() {
        val llBottomSheet = findViewById<CardView>(R.id.bottom_sheet)
        bottomSheetBehavior = BottomSheetBehavior.from(llBottomSheet)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        bottomSheetBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_COLLAPSED || newState == BottomSheetBehavior.STATE_HIDDEN)
                    Transition.fastFadeOut(bind.bgPopup, this@ComplaintDetailForAdminActivity, 0)
            }
            override fun onSlide(bottomSheet: View, slideOffset: Float) {}
        })
        bind.btDetailDone.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
            Transition.fastFadeIn(bind.bgPopup, this)
        }

        bind.bgPopup.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        }
    }

    /*
    * DONE COMPLAINT
    * */

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun onBackPressed() {
        bottomSheetBehavior.let {
            if (it.state == BottomSheetBehavior.STATE_EXPANDED) {
                it.state = BottomSheetBehavior.STATE_COLLAPSED
            } else {
                super.onBackPressed()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ProtocolCode.REQUEST_CODE) {
            if (resultCode == ProtocolCode.RESULT_CODE) {
                setResult(ProtocolCode.RESULT_CODE)
                finish()
            }
        }
    }

    /*
    * API
    * */

    private fun apiReject(note: String){
        if (InternetConnection.checkConnection(this@ComplaintDetailForAdminActivity)){
            showProgressBar()
            val postRepository = Repository.create()
            postRepository.rejectComplaint(
                SessionManager.getToken(this@ComplaintDetailForAdminActivity).toString(),
                dataPengaduan?.id!!,
                note
            )
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) { onFailure(t) }
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        onResponse(response, true)
                    }
                })
        } else this@ComplaintDetailForAdminActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun onFailure(t: Throwable) {
        Log.v("ERROR", t.message!!)
        hideProgressBar()
        ToastNotification.show(this@ComplaintDetailForAdminActivity, getString(R.string.terjadi_kesalahan_coba_lagi))
    }
    private fun onResponse(response: Response<JsonObject>, isForward: Boolean) {
        hideProgressBar()
        if (response.isSuccessful){
            val result = Gson().fromJson(response.body(), Division::class.java)
            if (result?.applicationSystem!=null){
                if (result.applicationSystem?.code == ResponseStatus.SUCCESS){
                    ToastNotification.show(this@ComplaintDetailForAdminActivity, result.applicationSystem?.message!!)
                    setResult(ProtocolCode.RESULT_CODE)
                    finish()
                }
            }
        } else {  Log.e("GET_GROUP_ERR", response.message()) }
    }

    private fun showProgressBar() { Transition.fadeIn(bind.spinKit, this) }
    private fun hideProgressBar() { Transition.fadeOut(bind.spinKit, this) }
}