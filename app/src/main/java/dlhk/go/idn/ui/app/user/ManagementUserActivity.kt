package dlhk.go.idn.ui.app.user

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.InternetConnection
import dlhk.go.idn.configs.Repository
import dlhk.go.idn.configs.SessionManager
import dlhk.go.idn.databinding.ActivityManagementUserBinding
import androidx.databinding.DataBindingUtil.setContentView
import dlhk.go.idn.helpers.Transition
import dlhk.go.idn.models.MUser
import dlhk.go.idn.models.User
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ManagementUserActivity : BaseActivity() {
    private lateinit var bind: ActivityManagementUserBinding
    private var users: MutableList<MUser> = arrayListOf()
    private var managementUserAdapter: ManagementUserAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = setContentView(this, R.layout.activity_management_user)
        bind.activity = this
        setToolbar(getString(R.string.title_management_user))
        initRecyclerView()
        onSearch()
        apiUsers("")
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun onSearch(){
        bind.etSearch.doAfterTextChanged {
            Log.d("search", it.toString())
            apiUsers(it.toString())
        }
    }

    private fun initRecyclerView() {
            if (managementUserAdapter == null) {
                managementUserAdapter = ManagementUserAdapter(users, this,
                    object : ManagementUserListener {
                        override fun onClick(user: MUser) {

                        }
                    }
                )
                bind.recyclerView.layoutManager = LinearLayoutManager(this)
                bind.recyclerView.adapter = managementUserAdapter
            }
    }

    private fun setViewNoResult() {
        bind.noResult.llResult.visibility = View.VISIBLE
        bind.recyclerView.visibility = View.GONE
        bind.noResult.imageResult.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.img_email))
        bind.noResult.tvMessageResult.text = getString(R.string.message_email_not_found)
    }

    /*
   * API REQUEST
   * */
    private fun apiUsers(keyword : String){
        if (InternetConnection.checkConnection(this@ManagementUserActivity)){
            showProgressBar()
            val postRepository = Repository.create()
            postRepository.getUsers(
                SessionManager.getToken(this@ManagementUserActivity).toString(),
                keyword)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) { onFailure(t) }
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        onResponse(response)
                    }
                })
        } else this@ManagementUserActivity.let { Alert.noConnectionDialog(it) }
    }
    private fun onFailure(t: Throwable) {
        Log.v("ERROR", t.message!!)
        hideProgressBar()
        ToastNotification.show(this@ManagementUserActivity, getString(R.string.terjadi_kesalahan_coba_lagi))
    }
    private fun onResponse(response: Response<JsonObject>) {
        hideProgressBar()
        if (response.isSuccessful){
            val user = Gson().fromJson(response.body(), User::class.java)
            if (user.applicationSystem != null) {
                if (ApplicationSystem.success(user.applicationSystem?.code!!)){
                    user?.data?.users?.let {
                        users.clear()
                        users.addAll(it)
                        if (it.size > 0) {
                            bind.noResult.llResult.visibility = View.GONE
                            bind.recyclerView.visibility = View.VISIBLE
                            managementUserAdapter?.notifyDataSetChanged()
                        } else setViewNoResult()
                    }
                } else isUnauthorized(user.applicationSystem!!)
            }
        } else {  Log.e("GET_GROUP_ERR", response.message()) }
    }

    private fun showProgressBar() { Transition.fadeIn(bind.spinKit, this) }
    private fun hideProgressBar() { Transition.fadeOut(bind.spinKit, this) }
}