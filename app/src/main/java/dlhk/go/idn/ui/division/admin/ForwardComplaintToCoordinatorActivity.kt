package dlhk.go.idn.ui.division.admin

import android.os.Bundle
import android.util.Log
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.databinding.ActivityForwardComplaintToCoordinatorBinding
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.Division
import dlhk.go.idn.models.DivisionData
import dlhk.go.idn.ui.complaint.DivisionListener
import dlhk.go.idn.ui.complaint.adapter.DivisionAdapter
import dlhk.go.idn.utils.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForwardComplaintToCoordinatorActivity : BaseActivity() {
    private lateinit var bind: ActivityForwardComplaintToCoordinatorBinding
    private var divisionAdapter: DivisionAdapter? = null
    private var divisions: MutableList<DivisionData> = mutableListOf()
    private var divisionSelected: DivisionData? = null
    private var complaintId: String? = ""
    private var description: String = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = DataBindingUtil.setContentView(this, R.layout.activity_forward_complaint_to_coordinator)
        bind.activity = this
        supportActionBar?.title = getString(R.string.title_accept_complaint)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        complaintId = intent.getStringExtra("complaintId")
        description = intent.getStringExtra("description").toString()
        setDivisionAdapter()
        apiDivision()
    }

    private fun setDivisionAdapter(){
        if (divisionAdapter == null) {
            divisionAdapter = DivisionAdapter(
                divisions,
                this,
                object : DivisionListener {
                    override fun onItemClick(dm: DivisionData, position: Int) {
                        divisionSelected = dm
                        for (i in 1..divisions.size){ divisions[i-1].checked = divisions[i-1] == dm }
                        refreshAdapter()
                    }
                }
            )
            bind.recyclerView.layoutManager = LinearLayoutManager(this)
            bind.recyclerView.adapter = divisionAdapter
        }
    }

    fun refreshAdapter() { divisionAdapter?.notifyDataSetChanged()}

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    fun actionSubmit() {
        if (divisionSelected == null)
            ToastNotification.show(this, "Silakan pilih divisi")
        else apiForward()
    }

    /*
    * API REQUEST
    * */
    private fun apiDivision(){
        if (InternetConnection.checkConnection(this@ForwardComplaintToCoordinatorActivity)){
            showProgressBar()
            val postRepository = Repository.create()

            if ( MUser?.role == Constants.ADMIN_DIVISION) {
                postRepository.refSubDivision(SessionManager.getToken(this@ForwardComplaintToCoordinatorActivity).toString(),
                    SessionManager.getUser(this@ForwardComplaintToCoordinatorActivity)?.division_code.toString())
                    .enqueue(object : Callback<JsonObject> {
                        override fun onFailure(call: Call<JsonObject>, t: Throwable) { onFailure(t) }
                        override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                            onResponse(response, false)
                        }
                    })
            } else {
                postRepository.division(SessionManager.getToken(this@ForwardComplaintToCoordinatorActivity).toString())
                    .enqueue(object : Callback<JsonObject> {
                        override fun onFailure(call: Call<JsonObject>, t: Throwable) { onFailure(t) }
                        override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                            onResponse(response, false)
                        }
                    })
            }
        } else this@ForwardComplaintToCoordinatorActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun apiForward(){
        if (InternetConnection.checkConnection(this@ForwardComplaintToCoordinatorActivity)){
            showProgressBar()
            var paramTo = ""
            val postRepository = Repository.create()
            paramTo = if ( MUser?.role == Constants.ADMIN_DIVISION) {
                Constants.FORWARD_TO_SUB_DIVISION
            } else {
                Constants.FORWARD_TO_ADMIN_DIVISION
            }
            postRepository.forwardTo(
                SessionManager.getToken(this@ForwardComplaintToCoordinatorActivity).toString(),
                complaintId!!,
                divisionSelected?.code!!,
                paramTo,
                description
                )
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) { onFailure(t) }
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        onResponse(response, true)
                    }
                })
        } else this@ForwardComplaintToCoordinatorActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun onFailure(t: Throwable) {
        Log.v("ERROR", t.message!!)
        hideProgressBar()
        ToastNotification.show(this@ForwardComplaintToCoordinatorActivity, getString(R.string.terjadi_kesalahan_coba_lagi))
    }
    private fun onResponse(response: Response<JsonObject>, isForward: Boolean) {
        hideProgressBar()
        if (response.isSuccessful){
            val result = Gson().fromJson(response.body(), Division::class.java)
            if (result?.applicationSystem!=null){
                if (result.applicationSystem?.code == ResponseStatus.SUCCESS){
                    if (isForward){
                        ToastNotification.show(this@ForwardComplaintToCoordinatorActivity, result.applicationSystem?.message!!)
                        setResult(ProtocolCode.RESULT_CODE)
                        finish()
                    } else {
                        divisions.addAll(result.data!!)
                        divisionAdapter?.notifyDataSetChanged()
                    }
                }
            }
        } else {  Log.e("GET_GROUP_ERR", response.message()) }
    }

    private fun showProgressBar() { Transition.fadeIn(bind.spinKit, this) }
    private fun hideProgressBar() { Transition.fadeOut(bind.spinKit, this) }
}