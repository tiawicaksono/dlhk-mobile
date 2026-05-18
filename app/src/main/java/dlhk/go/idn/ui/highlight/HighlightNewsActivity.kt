package dlhk.go.idn.ui.highlight

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ProtocolCode
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.databinding.ActivityHighlightNewsBinding
import dlhk.go.idn.models.Highlight
import dlhk.go.idn.models.HighlightList
import dlhk.go.idn.ui.highlight.component.HighlightNewsAdapter
import dlhk.go.idn.ui.highlight.component.HighlightNewsListener
import dlhk.go.idn.ui.highlight.component.HighlightNewsViewModel

class HighlightNewsActivity : BaseActivity(), View.OnClickListener {
    private lateinit var binding: ActivityHighlightNewsBinding
    private lateinit var viewModel: HighlightNewsViewModel
    private lateinit var highlightNewsAdapter: HighlightNewsAdapter
    private lateinit var lManager: LinearLayoutManager
    private lateinit var result: HighlightList

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this,R.layout.activity_highlight_news)
        viewModel = ViewModelProvider(this).get(HighlightNewsViewModel::class.java)
        viewModel.setActivity(this)
        init()
    }

    private fun init() {
        initToolbar()
        initListener()
        initList()
        setObserve()
        apiGetHighlightInfo()
    }

    private fun initToolbar() {
        setToolbar("Highlight Info")
    }

    private fun initListener() {
        binding.btCreate.setOnClickListener(this)
    }

    private fun initList() {
        highlightNewsAdapter = HighlightNewsAdapter(viewModel.getHighlightList(), object : HighlightNewsListener{
            override fun onItemClick(info: Highlight) {
                info.link.let {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(it))
                    startActivity(browserIntent)
                }
            }

            override fun onOptionClick(view: View, info: Highlight) {
                val popup = PopupMenu(this@HighlightNewsActivity, view)
                popup.inflate(R.menu.info_option_menu)
                popup.setOnMenuItemClickListener { item ->
                    when(item.itemId) {
                        R.id.edit -> toEditHighlightNews(info)
                        R.id.delete -> apiDelete(info.id)
                    }
                    true
                }
                popup.show()
            }

        })

        lManager = LinearLayoutManager(this)
        binding.recyclerView.apply {
            layoutManager = lManager
            adapter = highlightNewsAdapter
        }

        setEmpty()
    }

    private fun toEditHighlightNews(info: Highlight) {
        val intent = Intent(this, CreateHighlightNewsActivity::class.java)
        intent.putExtra("info", Gson().toJson(info))
        startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
    }

    private fun toCreateHighlightNews() {
        val intent = Intent(this, CreateHighlightNewsActivity::class.java)
        startActivityForResult(intent, ProtocolCode.REQUEST_CODE)
    }

    private fun setEmpty() {
        if (viewModel.getHighlightList().isEmpty()) {
            binding.tvNoResult.visibility = View.VISIBLE
        } else {
            binding.tvNoResult.visibility = View.GONE
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ProtocolCode.REQUEST_CODE) {
            if (resultCode == ProtocolCode.RESULT_CODE){
                apiGetHighlightInfo()
            }
        }
    }

    /**
     * Api
     * */

    private fun setObserve() {
        viewModel.getLoading().observe(this, Observer {
            if (it) binding.progressBar.visibility = View.VISIBLE
            else binding.progressBar.visibility = View.GONE
        })

        viewModel.getSuccess().observe(this, Observer {
            if (it.isSuccessful) {
                result = Gson().fromJson(it.body().toString(), HighlightList::class.java)
                result.let { list ->
                    list.applicationSystem.let { applicationSystem ->
                        if (applicationSystem.code == ResponseStatus.SUCCESS){
                            list.data.let { a ->
                                viewModel.getHighlightList().clear()
                                viewModel.getHighlightList().addAll(a?.attribute as MutableList<Highlight>)
                                highlightNewsAdapter.notifyDataSetChanged()
                                setEmpty()
                            }
                        } else applicationSystem.message.let { msg ->
                            ToastNotification.show(this, msg)
                        }
                    }
                }
            }
        })

        viewModel.getReqDelete().observe(this, Observer {
            apiGetHighlightInfo()
        })
    }

    private fun apiGetHighlightInfo() {
        viewModel.apiGetHighlightNews()
    }

    private fun apiDelete(id: Int) {
        viewModel.apiDeleteNews(id)
    }

    override fun onClick(v: View?) {
        if (v == binding.btCreate) {
            toCreateHighlightNews()
        }
    }
}