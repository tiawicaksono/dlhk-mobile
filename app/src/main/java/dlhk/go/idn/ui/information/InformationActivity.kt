package dlhk.go.idn.ui.information

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.RelativeLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.Alert
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.*
import dlhk.go.idn.models.Information
import dlhk.go.idn.models.InformationList
import dlhk.go.idn.ui.information.adapter.NewsAdapter
import dlhk.go.idn.utils.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class InformationActivity : BaseActivity() {
    private lateinit var rlProgressBar: RelativeLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressbarNext: ProgressBar
    private lateinit var btAdd: FloatingActionButton

    private var linearLayoutManager: LinearLayoutManager? = null
    private var result: InformationList? = null
    private var informationList: MutableList<Information>? = mutableListOf()
    private var newsAdapter: NewsAdapter? = null
    private var isLoadMore = false
    private var isRequest = false
    private var editMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_informasi)
        supportActionBar?.title = getString(R.string.informasi)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        rlProgressBar = findViewById(R.id.rlProgressBar)
        recyclerView = findViewById(R.id.rvInformasi)
        progressbarNext = findViewById(R.id.progressBarNext)
        btAdd = findViewById(R.id.btAdd)

        MUser?.role.let {
            if (it == Constants.ADMIN) {
                editMode = true
                btAdd.visibility = View.VISIBLE
            }
        }

        initRecyclerView()
        setView()
    }

    private fun setView() {
        apiGetNews(View.VISIBLE)
        actionBtAdd()
    }

    private fun actionBtAdd() {
        btAdd.setOnClickListener {
            val intent = Intent(this, CreateInformationActivity::class.java)
            startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun initRecyclerView(){
        if (newsAdapter == null) {
            newsAdapter =
                NewsAdapter(
                    informationList!!,
                    editMode,
                    object : InformationListener {
                        override fun onItemClick(information: Information) {
                            val intent = Intent(this@InformationActivity, InformationDetailActivity::class.java)
                            information.media.let {
                                if (it.size > 0) {
                                    intent.putExtra("imgName",it[0].nama)
                                }
                            }

                            intent.putExtra("title", information.judul)
                            intent.putExtra("description", information.deskripsi)
                            startActivity(intent)
                        }

                        override fun onOptionClick(view: View, info: Information) {
                            val popup = PopupMenu(this@InformationActivity, view)
                            popup.inflate(R.menu.info_option_menu)
                            popup.setOnMenuItemClickListener { item ->
                                when(item.itemId) {
                                    R.id.edit -> toEditInformation(info)
                                    R.id.delete -> apiDeleteNews(View.VISIBLE, info.id)
                                }
                                true
                            }
                            popup.show()
                        }
                    }
                )
            linearLayoutManager = LinearLayoutManager(this@InformationActivity)
            recyclerView.layoutManager = linearLayoutManager
            recyclerView.adapter = newsAdapter
            recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener(){
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    val countItem = linearLayoutManager?.itemCount
                    val lastVisiblePosition = linearLayoutManager?.findLastCompletelyVisibleItemPosition()
                    val isLastPosition = countItem?.minus(1) == lastVisiblePosition

                    result?.data?.dataProvider?.total?.let { total ->
                        countItem?.let {
                            if (isLastPosition && it < total) {
                                isLoadMore = true
                                result?.data?.dataProvider?.next?.let { n ->
                                    if (n > -1) {
                                        if (!isRequest){
                                            isRequest = true
                                            apiGetNews(View.VISIBLE, n.toString())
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

    private fun toEditInformation(info: Information) {
        val intent = Intent(this@InformationActivity, CreateInformationActivity::class.java)
        intent.putExtra("editMode", true)
        intent.putExtra("data", Gson().toJson(info))
        startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ProtocolCode.REQUEST_CODE) {
            if (resultCode == ProtocolCode.RESULT_CODE) {
                isLoadMore = false
                apiGetNews(View.VISIBLE)
            }
        }
    }

    /*
    * API
    * */

    private fun apiGetNews(visibility: Int, current: String = "0"){
        if (InternetConnection.checkConnection(this@InformationActivity)){
            showProgressBar(visibility)
            val postRepository = Repository.create()
            postRepository.berita(current)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        isRequest = false
                        hideProgressBar()
                        ToastNotification.show(this@InformationActivity,
                            getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        isRequest = false
                        hideProgressBar()
                        Log.v("RESPONSE", response.body().toString())
                        if (response.isSuccessful){
                            result = Gson().fromJson(response.body().toString(), InformationList::class.java)
                            result.let { list ->
                                list?.applicationSystem.let { applicationSystem ->
                                    if (applicationSystem?.code == ResponseStatus.SUCCESS){
                                        if (isLoadMore) {
                                            informationList?.addAll(result?.data?.attribute!!)
                                            newsAdapter?.notifyDataSetChanged()
                                            isLoadMore = false
                                        } else {
                                            list?.data?.attribute?.let {
                                                informationList?.clear()
                                                informationList?.addAll(it)
                                                newsAdapter?.notifyDataSetChanged()
                                            }
                                        }
                                    } else applicationSystem?.message?.let {
                                        ToastNotification.show(this@InformationActivity, it)
                                    }
                                }
                            }
                        } else {
                            isLoadMore = false
                            Log.e("GET_GROUP_ERR", response.message())
                        }
                    }
                })
        } else this@InformationActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun apiDeleteNews(visibility: Int, id: Int){
        if (InternetConnection.checkConnection(this@InformationActivity)){
            showProgressBar(visibility)
            val postRepository = Repository.create()
            postRepository.deleteInfo(
                SessionManager.getToken(this@InformationActivity).toString(),
                id.toString())
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        hideProgressBar()
                        ToastNotification.show(this@InformationActivity,
                            getString(R.string.terjadi_kesalahan_coba_lagi))
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        hideProgressBar()
                        Log.v("RESPONSE", response.body().toString())
                        if (response.isSuccessful){
                            result = Gson().fromJson(response.body().toString(), InformationList::class.java)
                            result.let { list ->
                                list?.applicationSystem.let { applicationSystem ->
                                    ToastNotification.show(this@InformationActivity, applicationSystem?.message.toString())
                                    if (applicationSystem?.code == ResponseStatus.SUCCESS){
                                        isLoadMore = false
                                        apiGetNews(View.VISIBLE)
                                    }
                                }
                            }
                        } else {  Log.e("GET_ERR", response.message()) }
                    }
                })
        } else this@InformationActivity.let { Alert.noConnectionDialog(it) }
    }

    private fun showProgressBar(visibility: Int) {
        rlProgressBar.visibility = visibility
        if (isLoadMore) progressbarNext.visibility = View.VISIBLE
    }

    private fun hideProgressBar() {
        rlProgressBar.visibility = View.GONE
        if (isLoadMore) progressbarNext.visibility = View.GONE
    }
}