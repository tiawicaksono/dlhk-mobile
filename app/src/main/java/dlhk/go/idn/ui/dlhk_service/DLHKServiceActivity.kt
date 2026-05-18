package dlhk.go.idn.ui.dlhk_service

import android.os.Bundle
import android.util.Log
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.databinding.ActivityDlhkserviceBinding
import dlhk.go.idn.models.DLHKService
import dlhk.go.idn.models.DLHKServiceResponse
import dlhk.go.idn.ui.dlhk_service.component.DLHKServiceViewModel
import dlhk.go.idn.ui.dlhk_service.component.DLHKServicesAdapter
import android.content.Intent
import android.net.Uri
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import dlhk.go.idn.ui.dlhk_service.component.CreateDlhkServiceDialog
import dlhk.go.idn.ui.dlhk_service.component.OptionDlhkServiceDialog
import dlhk.go.idn.utils.Constants


class DLHKServiceActivity : BaseActivity() {
    private lateinit var binding: ActivityDlhkserviceBinding
    private lateinit var viewModel: DLHKServiceViewModel
    private lateinit var result: DLHKServiceResponse
    private lateinit var dlhkServicesAdapter: DLHKServicesAdapter
    private var services: MutableList<DLHKService> = mutableListOf()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_dlhkservice)
        viewModel = ViewModelProvider(this).get(DLHKServiceViewModel::class.java)
        viewModel.setActivity(this)
        init()
    }

    private fun init() {
        initToolbar()
        initServiceList()
        setObserve()
        apiGetDlhkService()
        initListener()
        initButtonFloating()
    }

    private fun initToolbar() {
        changeStatusBar(binding.root, R.color.white)
        setToolbar(binding.toolbar, "Layanan DLHK", R.color.white)
    }

    private fun initButtonFloating() {
        if (MUser?.role == Constants.ADMIN) {
            binding.btCreateService.visibility = View.VISIBLE
        }
    }

    private fun initListener() {
        binding.btCreateService.setOnClickListener {
            openCreateServiceDialog(DLHKService(0,"",""))
        }
    }

    private fun initServiceList() {
        val isAdmin = MUser?.role == Constants.ADMIN || MUser?.role == Constants.SUPER_ADMIN
        dlhkServicesAdapter = DLHKServicesAdapter( isAdmin ,services, object: DLHKServicesAdapter.DLHKServiceListener {
            override fun onItemClick(url: String) {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(browserIntent)
            }

            override fun onOptionClick(service: DLHKService) {
                openOptionServiceDialog(service)
            }
        })
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@DLHKServiceActivity)
            adapter = dlhkServicesAdapter
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    /**
     * OnClick
     * */

    private fun openOptionServiceDialog(dlhkService: DLHKService) {
        val optionDialog = OptionDlhkServiceDialog()
        optionDialog.setService(dlhkService)
        optionDialog.setListener(object : OptionDlhkServiceDialog.ItemClickListener{
            override fun onEdit(service: DLHKService) {
                openCreateServiceDialog(service, isEdit = true)
                optionDialog.dismiss()
            }

            override fun onDelete(service: DLHKService) {
                apiDeleteDlhkService(service.id)
                optionDialog.dismiss()
            }

        })
        optionDialog.show(supportFragmentManager, "option_dialog")
    }

    private fun openCreateServiceDialog(service: DLHKService, isEdit: Boolean = false) {
        val createDialog = CreateDlhkServiceDialog()
        createDialog.setIsEdit(isEdit)
        createDialog.setService(service)
        createDialog.setListener(object : CreateDlhkServiceDialog.ItemClickListener{
            override fun onSave(service: DLHKService) {
                if (isEdit)
                    apiUpdateDlhkService(service.id, service.name, service.url)
                else
                    apiCreateDlhkService(service.name, service.url)
                createDialog.dismiss()
            }
        })
        createDialog.show(supportFragmentManager, "create_dialog")
    }

    /**
     * Api
     * */

    private fun setObserve() {
        viewModel.getSuccess().observe(this, Observer { response ->
            if (response.isSuccessful) {
                result = Gson().fromJson(
                    response.body()?.toString(),
                    DLHKServiceResponse::class.java
                )
                if (result.applicationSystem.code == ResponseStatus.SUCCESS) {
                    services.clear()
                    services.addAll(result.data)
                    dlhkServicesAdapter?.notifyDataSetChanged()
                } else ToastNotification.show(
                    this,
                    result?.applicationSystem?.message.toString()
                )
            } else {
                Log.e("GET_GROUP_ERR", response.message())
            }
        })

        viewModel.createDlhkService().observe(this, Observer { response ->
            if (response.isSuccessful) {
                result = Gson().fromJson(
                    response.body()?.toString(),
                    DLHKServiceResponse::class.java
                )
                if (result.applicationSystem.code == ResponseStatus.SUCCESS) {
                    apiGetDlhkService()
                } else ToastNotification.show(
                    this,
                    result?.applicationSystem?.message.toString()
                )
            } else {
                Log.e("GET_GROUP_ERR", response.message())
            }
        })

        viewModel.updateDlhkService().observe(this, Observer { response ->
            if (response.isSuccessful) {
                result = Gson().fromJson(
                    response.body()?.toString(),
                    DLHKServiceResponse::class.java
                )
                if (result.applicationSystem.code == ResponseStatus.SUCCESS) {
                    apiGetDlhkService()
                } else ToastNotification.show(
                    this,
                    result?.applicationSystem?.message.toString()
                )
            } else {
                Log.e("GET_GROUP_ERR", response.message())
            }
        })

        viewModel.deleteDlhkService().observe(this, Observer { response ->
            if (response.isSuccessful) {
                result = Gson().fromJson(
                    response.body()?.toString(),
                    DLHKServiceResponse::class.java
                )
                if (result.applicationSystem.code == ResponseStatus.SUCCESS) {
                    apiGetDlhkService()
                } else ToastNotification.show(
                    this,
                    result?.applicationSystem?.message.toString()
                )
            } else {
                Log.e("GET_GROUP_ERR", response.message())
            }
        })

        viewModel.getLoading().observe(this, Observer {
            if (it) binding.progressBar.visibility = View.VISIBLE
            else binding.progressBar.visibility = View.GONE
        })
    }

    private fun apiGetDlhkService() {
       viewModel.apiGetDlhkService()
    }

    private fun apiCreateDlhkService(name: String, url: String) {
        viewModel.apiCreateDlhkService(token, name, url)
    }

    private fun apiUpdateDlhkService(id: Int, name: String, url: String) {
        viewModel.apiUpdateDlhkService(token, id, name, url)
    }

    private fun apiDeleteDlhkService(id: Int) {
        viewModel.apiDeleteDlhkService(token, id)
    }
}