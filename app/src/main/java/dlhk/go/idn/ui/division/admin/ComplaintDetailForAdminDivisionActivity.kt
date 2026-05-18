package dlhk.go.idn.ui.division.admin

import android.content.Intent
import android.os.Bundle
import android.os.Handler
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
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.ActivityDetailComplaintForAdminDivisionBinding
import dlhk.go.idn.helpers.Keyboard
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.ComplaintItems
import dlhk.go.idn.models.DataPengaduan
import dlhk.go.idn.models.Division
import dlhk.go.idn.models.Photos
import dlhk.go.idn.ui.admin.vm.ComplainDetailForAdminViewModel
import dlhk.go.idn.ui.app.VideoPlayerActivity
import dlhk.go.idn.ui.division.coordinator.DivisionDoFragment
import dlhk.go.idn.utils.DateUtils
import dlhk.go.idn.utils.MediaUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

class ComplaintDetailForAdminDivisionActivity : BaseActivity() {
    private lateinit var bind: ActivityDetailComplaintForAdminDivisionBinding
    private lateinit var vm: ComplainDetailForAdminViewModel
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<CardView>
    var dataPengaduan: ComplaintItems? = null
    private var canPickDate: Boolean? = false
    private var from: String? = ""
    private var paramDeadline: String? = ""
    private var actionApiCancel: Boolean? = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = DataBindingUtil.setContentView(this, R.layout.activity_detail_complaint_for_admin_division)
        bind.activity = this
        vm = ViewModelProvider(this).get(ComplainDetailForAdminViewModel::class.java)
        setToolbar(getString(R.string.detail_pengaduan))
        from = intent.getStringExtra("from")
        dataPengaduan = Gson().fromJson(intent.getStringExtra("strDataPengaduan"), ComplaintItems::class.java)
        setView()
    }

    private fun setView() {
        configureBackdrop()
        setViewAdmin()
        setImage()
        setText()
    }

    private fun setViewAdmin()  {
        when (dataPengaduan?.status) {
            DataPengaduan.STATUS_AD_FORWARDED -> {
                bind.llAction.visibility = View.VISIBLE
                bind.buttonReject.visibility = View.VISIBLE
            }
            else -> {
                bind.llAction.visibility = View.GONE
                when (dataPengaduan?.status) {
                    DataPengaduan.STATUS_ACCEPTED -> {
                        bind.llDoneOrProgress.visibility = View.VISIBLE
                        bind.btDetailDone.visibility = View.GONE
                        bind.btReject2.visibility = View.VISIBLE
                        bind.status.text = ""
                        bind.tvMessageFinished.setBackgroundColor(ContextCompat.getColor(this, R.color.colorPrimary))
                        bind.tvMessageFinished.text = getString(R.string.msg_received_by_coordinator)
                    }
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

    private fun setImage() {
        dataPengaduan?.media.let {
            var imgUrlReporter = ""
            var imgProofUrl = ""
            dataPengaduan?.media?.forEach {
                if ( it.id == dataPengaduan?.id_media_pengaduan) {
                    vm.setExtension(it.extension)
                    if (MediaUtils.isImage(vm.getExtension())) {
                        setImage(it.nama)
                    } else if (MediaUtils.isVideo(vm.getExtension())) {
                        setVideo(it.nama)
                    }
                }  else if (it.id == dataPengaduan?.id_media_selesai) {
                    bind.popup.msgNoProofImage.visibility = View.GONE
                    imgProofUrl = it.nama
                }
            }

            MediaUtils.showImage(ApplicationConfig.BASE_MEDIA_URL+imgProofUrl, bind.popup.proofImage) // done picture
        }
    }

    private fun setImage(fileName: String) {
        vm.setImgUrl(ApplicationConfig.BASE_MEDIA_URL+fileName)
        MediaUtils.showImage(vm.getImgUrl(), bind.imageView) // complaint picture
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
        bind.tiket.text = dataPengaduan?.id
        when (dataPengaduan?.status) {
            DataPengaduan.STATUS_NEW -> {
                bind.status.setTextColor(ContextCompat.getColor(this@ComplaintDetailForAdminDivisionActivity, R.color.colorPrimary))
                bind.status.text = getString(R.string.baru)
                bind.llDikerjakanOleh.visibility = View.GONE
                bind.llSampaiTanggal.visibility = View.GONE
                bind.dividerDikerjakanOleh.visibility = View.GONE
                bind.dividerDeadLine.visibility = View.GONE
            }
            DataPengaduan.STATUS_PROGRESS -> {
                bind.status.setTextColor(ContextCompat.getColor(this@ComplaintDetailForAdminDivisionActivity, R.color.quantum_googred))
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
                bind.status.setTextColor(ContextCompat.getColor(this@ComplaintDetailForAdminDivisionActivity, R.color.dark))
                bind.status.text = getString(R.string.selesai_diperbaiki)

                // for setting view popup
                bind.popup.popupDoneBy.text = "Divisi :" + dataPengaduan?.division?.name + ", Koordinator: " + dataPengaduan?.done_by?.nama
                bind.popup.popupDoneDate.text = dataPengaduan?.finish_at?.let {
                    DateUtils.formatFullDate( it )
                }
                bind.popup.popupDoneNote.text = dataPengaduan?.finish_note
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
    fun actionAccept() {
        val intent = Intent(this@ComplaintDetailForAdminDivisionActivity, ForwardComplaintToCoordinatorActivity::class.java)
        intent.putExtra("complaintId", dataPengaduan?.id)
        intent.putExtra("description", dataPengaduan?.pengaduan)
        startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
    }

    fun actionReject() {
        bind.containerReject.visibility = View.VISIBLE
        bind.containerDetail.visibility = View.GONE
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
        Transition.fastFadeIn(bind.bgPopup, this)
    }

    override fun onSupportNavigateUp(): Boolean {
        hidePanelFromBack()
        return true
    }

    override fun onBackPressed() {
        hidePanelFromBack()
    }

    private fun hidePanelFromBack() {
        bottomSheetBehavior.let {
            if (it.state == BottomSheetBehavior.STATE_EXPANDED) {
                it.state = BottomSheetBehavior.STATE_COLLAPSED
            } else {
                super.onBackPressed()
            }
        }
    }

    fun hideFinishPanel(finish: Boolean) {
        bottomSheetBehavior.let {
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
        val llBottomSheet = findViewById<CardView>(R.id.bottom_sheet)
        bottomSheetBehavior = BottomSheetBehavior.from(llBottomSheet)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        bottomSheetBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_COLLAPSED || newState == BottomSheetBehavior.STATE_HIDDEN)
                    Transition.fastFadeOut(bind.bgPopup, this@ComplaintDetailForAdminDivisionActivity, 0)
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

    fun apiReturnToAdmin() {
        if (bind.etReject.text.isNotEmpty()) {
            dataPengaduan?.id?.let { apiReturnToAdmin(it) }
        } else {
            ToastNotification.show(this@ComplaintDetailForAdminDivisionActivity, getString(R.string.msg_reject_note_empty))
        }
    }
    private fun apiReturnToAdmin(id: String){
        if (InternetConnection.checkConnection(this@ComplaintDetailForAdminDivisionActivity)){
            showProgressBar(bind.progressBarReject)
            val postRepository = Repository.create()
            postRepository.returnToAdmin(
                SessionManager.getToken(this@ComplaintDetailForAdminDivisionActivity).toString(),
                id,
                bind.etReject.text.toString()
            ).enqueue(object : Callback<JsonObject> {
                override fun onFailure(call: Call<JsonObject>, t: Throwable) { onFailure(t, bind.progressBarReject) }
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    onResponse(response, bind.progressBarReject)
                }
            })

        } else this@ComplaintDetailForAdminDivisionActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun onFailure(t: Throwable, progressbar: View) {
        Log.v("ERROR", t.message!!)
        hideProgressBar(progressbar)
        ToastNotification.show(this@ComplaintDetailForAdminDivisionActivity, getString(R.string.terjadi_kesalahan_coba_lagi))
    }
    private fun onResponse(response: Response<JsonObject>, progressbar: View) {
        hideProgressBar(progressbar)
        if (response.isSuccessful){
            val result = Gson().fromJson(response.body(), Division::class.java)
            if (result?.applicationSystem!=null){
                if (result.applicationSystem?.code == ResponseStatus.SUCCESS){
                    ToastNotification.show(this@ComplaintDetailForAdminDivisionActivity, result.applicationSystem?.message!!)
                    setResult(ProtocolCode.RESULT_CODE)
                    finish()
                }
            }
        } else {  Log.e("GET_GROUP_ERR", response.message()) }
    }

    private fun showProgressBar(view: View) { Transition.fadeIn(view, this) }
    private fun hideProgressBar(view: View) { Transition.fadeOut(view, this) }
}