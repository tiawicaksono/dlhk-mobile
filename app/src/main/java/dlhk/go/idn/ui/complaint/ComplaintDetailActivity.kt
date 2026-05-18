package dlhk.go.idn.ui.complaint

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.gson.Gson
import com.squareup.picasso.Picasso
import com.stfalcon.imageviewer.StfalconImageViewer
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.ActivityDetailPengaduanBinding
import dlhk.go.idn.models.*
import dlhk.go.idn.ui.app.VideoPlayerActivity
import dlhk.go.idn.ui.app.component.ActionExitDialogFragment
import dlhk.go.idn.ui.complaint.component.ComplaintDetailViewModel
import dlhk.go.idn.utils.DateUtils
import dlhk.go.idn.utils.MediaUtils
import kotlinx.android.synthetic.main.item_trace.*

class ComplaintDetailActivity : BaseActivity() {
    private lateinit var binding: ActivityDetailPengaduanBinding
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<CardView>
    private lateinit var viewModel: ComplaintDetailViewModel
    private var response: ComplaintDetailResponse? = null
    private var complaintItems: ComplaintItemsForDetail? = null
    private var complaintId: String = ""
    private var withNotification: Boolean = false
    private var extension = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_detail_pengaduan)
        viewModel = ViewModelProvider(this).get(ComplaintDetailViewModel::class.java)
        init()
    }

    private fun init() {
        binding.activity = this
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar, getString(R.string.detail_pengaduan), R.color.white)
        viewModel.setActivity(this)
        intent?.extras?.let {
            complaintId = it.getString("complaint_id","")
            withNotification = it.getBoolean("with_notification", false)
        }
        observe()
        apiGetDetail()
    }

    private fun setData() {
        response?.data?.detail?.let {
            complaintItems = response?.data?.detail
            if (withNotification) {
                setNotificationDetail()
            }
            Log.v("DETAIL ID", it.id)
            Log.v("DETAIL STATUSSS", it.status)
            setImage()
            if (it.pengaduan.isNotEmpty())
                setDescription(it.pengaduan)
            setLocation(it.lokasi)
            it.reporter?.nama?.let { name -> setReporterName(name) } ?:setReporterName("-")
            it.reporter?.no_telepon?.let { hp -> setPhoneNumber(hp) } ?:setPhoneNumber("-")
            setReportedOn(it.created_at)
            setTicketNumber(it.id)
            setViewByProgressStatus(it)
        }
    }

    private fun setNotificationDetail() {
//        binding.containerNotification.visibility = View.VISIBLE
    }

    private fun setImage() {
        complaintItems?.media?.let {
            var imgUrlReporter = ""
            var imgProofUrl = ""
            imgUrlReporter = it.nama
            extension = it.extension
            if(MediaUtils.isImage(extension)){
                MediaUtils.showImage(ApplicationConfig.BASE_MEDIA_URL+imgUrlReporter, binding.imageView) // complaint picture
            } else if (MediaUtils.isVideo(extension)){
                binding.imageView.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.bg_play_video))
            }
           //            MediaUtils.showImage(ApplicationConfig.BASE_MEDIA_URL+imgProofUrl, bind.popup.proofImage) // done picture
        }
    }

    fun openMedia() {
        if(MediaUtils.isImage(extension))
            openImage()
        else if(MediaUtils.isVideo(extension))
            openVideo()
    }

    private fun openVideo() {
        complaintItems?.media?.let {
            val intent = Intent(this, VideoPlayerActivity::class.java)
            intent.putExtra("url", ApplicationConfig.BASE_MEDIA_URL + it.nama )
            startActivity(intent)
        }

    }

    fun openImage() {
        complaintItems?.media?.let {
            StfalconImageViewer.Builder<Photos>(this , listOf(Photos(ApplicationConfig.BASE_MEDIA_URL + it.nama))) { view, image ->
                Picasso.get().load(image.url).into(view)
            }.show()
        }
    }

    private fun setDescription(description: String) {
        binding.tvDescription.text = description;
    }

    private fun setLocation(location: String) {
        binding.tvLocation.text = location
    }

    private fun setReporterName(reporterName: String) {
        binding.tvReporterName.text = reporterName
    }

    private fun setPhoneNumber(phoneNumber: String) {
        binding.tvPhoneNumber.text = phoneNumber
    }

    private fun setReportedOn(date: String) {
        binding.tvReportDate.text = DateUtils.fullDateTime(date)
    }

    private fun setTicketNumber(ticketNumber: String) {
        binding.tvTicketNumber.text = ticketNumber;
    }

    private fun setViewByProgressStatus(item: ComplaintItemsForDetail) {
        when (item.status) {
            DataPengaduan.STATUS_NEW -> {
                setViewProgressNew()
            }
            DataPengaduan.STATUS_DONE -> {
                setViewProgressDone(item)
            }
            DataPengaduan.STATUS_PROGRESS -> {
                setViewProgressDoing(item)
            }
            DataPengaduan.STATUS_ACCEPTED, DataPengaduan.STATUS_AD_FORWARDED -> {
                setViewProgressAccepted()
            }
            DataPengaduan.STATUS_REJECTED -> {
                item.reject_note?.let {
                    setViewProgressDecline(it)
                } ?: setViewProgressDecline("-")
            }
        }
    }

    private fun setViewProgressNew() {
        binding.status.text = getString(R.string.status_reported)
        binding.status.background = ContextCompat.getDrawable(this, R.drawable.bg_status_new)
        binding.containerBottom.visibility = View.GONE
        binding.tvDeadline.visibility = View.GONE
        if (withNotification) {
            binding.containerNotification.visibility = View.VISIBLE
            binding.lblDeclineTitle.visibility = View.GONE
            binding.tvNotifDesc.text= "Pengaduan terkirim, menunggu validasi."
        }
    }

    private fun setViewProgressDone(item: ComplaintItemsForDetail) {
        binding.status.text = getString(R.string.status_done)
        binding.status.background = ContextCompat.getDrawable(this, R.drawable.bg_status_done)
        binding.tvDeadline.visibility = View.GONE
        openProofCompleted(item)
        if (withNotification) {
            binding.containerNotification.visibility = View.VISIBLE
            binding.lblDeclineTitle.visibility = View.GONE
            binding.tvNotifDesc.text = "Perbaikan telah selesai dilakukan."
        }
    }

    private fun setViewProgressAccepted() {
        binding.status.text = getString(R.string.status_accepted)
        binding.status.background = ContextCompat.getDrawable(this, R.drawable.bg_status_reported)
        binding.containerBottom.visibility = View.GONE
        binding.tvDeadline.visibility = View.GONE
        if (withNotification) {
            binding.containerNotification.visibility = View.VISIBLE
            binding.lblDeclineTitle.visibility = View.GONE
            binding.tvNotifDesc.text= "Pengaduan telah diteruskan ke divisi terkait."
        }
    }

    private fun setViewProgressDoing(item: ComplaintItemsForDetail) {
        binding.status.text = getString(R.string.status_repairing)
        binding.status.background = ContextCompat.getDrawable(this, R.drawable.bg_status_progress)
        binding.containerBottom.visibility = View.GONE
        binding.tvDeadline.text = "Target selesai ${item.deadline}"
        if (withNotification) {
            binding.containerNotification.visibility = View.VISIBLE
            binding.lblDeclineTitle.visibility = View.GONE
            item.officer?.let { binding.tvNotifDesc.text= getString(R.string.msg_notification_doing, it.name) }
        }
    }

    private fun setViewProgressDecline(declineDescription: String) {
        binding.status.text = getString(R.string.status_decline)
        binding.status.background = ContextCompat.getDrawable(this, R.drawable.bg_status_decline)
        binding.containerBottom.visibility = View.GONE
        binding.containerNotification.visibility = View.VISIBLE
        binding.tvNotifDesc.text = declineDescription
        binding.tvNotifDesc.setCompoundDrawables(null,null,null,null)
        binding.tvDeadline.visibility = View.GONE
    }

    fun openProofCompleted(item: ComplaintItemsForDetail) {
        binding.btSeeResult.setOnClickListener {
            var imageUrl = ""
            var note = ""
            item.proof_completed?.nama?.let {
                imageUrl = it
            }

            item.finish_note?.let { n ->
                note = n
            }
            val infoDialogFragment = BottomSheetProofCompleted.newInstance(imageUrl,note)
            infoDialogFragment.show(supportFragmentManager, ActionExitDialogFragment.TAG)
        }
    }



    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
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

    private fun observe() {
        viewModel.getLoading().observe(this, Observer {
            if (it) binding.progressBar.visibility = View.VISIBLE
            else binding.progressBar.visibility = View.GONE
        })

        viewModel.getReqDetail().observe(this, Observer {
            if (it.isSuccessful) {
                response = Gson().fromJson(it.body(), ComplaintDetailResponse::class.java)
                if (response?.applicationSystem!=null){
                    if (response?.applicationSystem?.code == ResponseStatus.SUCCESS){
                        setData()
                    } else {
                        response?.applicationSystem?.message?.let { msg ->
                            ToastNotification.show(this@ComplaintDetailActivity, msg)
                        }
                    }
                }
            }
        })
    }

    /*
    * Api
    * */

    private fun apiGetDetail() {
        viewModel.apiGetDetail(complaintId)
    }
}