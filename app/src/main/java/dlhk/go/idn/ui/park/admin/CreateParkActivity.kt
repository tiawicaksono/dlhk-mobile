package dlhk.go.idn.ui.park.admin

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ProtocolCode
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.databinding.ActivityCreateParkBinding
import dlhk.go.idn.models.*
import dlhk.go.idn.ui.park.component.ParkListViewModel

class CreateParkActivity : BaseActivity(), View.OnClickListener {
    private lateinit var binding: ActivityCreateParkBinding
    private lateinit var viewModel: ParkListViewModel
    private var editMode = false
    private var parkId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_create_park)
        viewModel = ViewModelProvider(this).get(ParkListViewModel::class.java)
        viewModel.setActivity(this)
        init()
    }

    private fun init() {
        initToolbar()
        initIntent()
        initListener()
        setObserve()
        apiGetParkTypes()


        if (editMode)
            initEditMode()

    }

    private fun initToolbar() {
        setToolbar( getString(R.string.title_add_park))
    }

    private fun initIntent() {
        intent.extras?.let {
            if (it.containsKey("editMode")) {
                editMode = it.getBoolean("editMode", false)
                val park = Gson().fromJson(it.getString("park"), Park::class.java)
                viewModel.setPark(park)
            }
        }
    }


    private fun initEditMode() {
        viewModel.getPark().let { p ->
            p.name.let { binding.etName.setText(it)}
            p.location.let { binding.etLocation.setText(it)}
            p.large.let { binding.etLarge.setText(it.toString())}
            p.region.let { binding.etRegion.setText(it)}
        }
    }

    private fun initListener() {
        binding.btCreate.setOnClickListener(this)
    }

    private fun initSpinnerType() {
        val parkTypes = resources.getStringArray(R.array.park_types)
        val adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item, parkTypes)
        binding.spType.adapter = adapter
        binding.spType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onNothingSelected(parent: AdapterView<*>?) { }
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (position) {
                    1 -> {
                        viewModel.setParkTypeSelected(ParkType.TYPE_TAMAN_AKTIF)
                    }
                    2 -> {
                        viewModel.setParkTypeSelected(ParkType.TYPE_PASIF_FASUM)
                    }
                    3 -> {
                        viewModel.setParkTypeSelected(ParkType.TYPE_PASIF_MEDIAN)
                    }
                    4 -> {
                        viewModel.setParkTypeSelected(ParkType.TYPE_PASIF_BAHU)
                    }
                    5 -> {
                        viewModel.setParkTypeSelected(ParkType.TYPE_PASIF_PEDESTRIAN)
                    }
                }
            }

        }

        if (editMode)
        viewModel.getPark().let {
            it.type.let { t ->
                when (t.type) {
                    ParkType.TYPE_TAMAN_AKTIF -> {
                        binding.spType.setSelection(1)
                    }
                    ParkType.TYPE_PASIF_FASUM -> {
                        binding.spType.setSelection(2)
                    }
                    ParkType.TYPE_PASIF_MEDIAN -> {
                        binding.spType.setSelection(3)
                    }
                    ParkType.TYPE_PASIF_BAHU -> {
                        binding.spType.setSelection(4)
                    }
                    ParkType.TYPE_PASIF_PEDESTRIAN -> {
                        binding.spType.setSelection(5)
                    }
                }
            }
        }


    }


    private fun validation() {
        if (binding.etName.text.toString().isNotEmpty()) {
            if (binding.etLarge.text.toString().isNotEmpty()) {
                if (viewModel.getParkTypeSelected().isNotEmpty()) {
                    if (binding.etLarge.text.toString().isNotEmpty()) {

                        viewModel.setPark(Park(parkId,
                        binding.etName.text.toString(),
                        binding.etLocation.text.toString(),
                        ParkType(0,"", viewModel.getParkTypeSelected()),
                        binding.etLarge.text.toString
                        ().toDouble(),
                        binding.etRegion.text.toString()))

                        if (editMode) apiUpdatePark()
                        else apiCreatePark()

                    } else binding.etLarge.error = "Luas taman harus diisi"
                } else ToastNotification.show(this, "Silahkan pilih tipe taman")
            } else binding.etLocation.error = "Lokasi harus diisi"
        } else binding.etName.error = "Nama harus diisi"
    }

    /**
     * Api
     **/

    private fun setObserve() {


        viewModel.getLoading().observe(this, Observer {
            if (it) {
                binding.progressBar.visibility = View.VISIBLE
                binding.btCreate.isEnabled = false
            } else {
                binding.progressBar.visibility = View.GONE
                binding.btCreate.isEnabled = true
            }
        })

        viewModel.getReqParkType().observe(this, Observer {
            if (it.isSuccessful) {
                val result = Gson().fromJson(it.body().toString(), ParkTypeList::class.java)
                result.let { list ->
                    list.applicationSystem.let { applicationSystem ->
                        if (applicationSystem.code == ResponseStatus.SUCCESS){
                            list.data.let { a ->
                                viewModel.getParkTypes().clear()
                                viewModel.getParkTypes().addAll(a?.attribute as MutableList<ParkType>)
                                initSpinnerType()
                            }
                        } else applicationSystem.message.let { msg ->
                            ToastNotification.show(this, msg)
                        }
                    }
                }
            }
        })

        viewModel.getReqCreatePark().observe(this, Observer {
            if (it.isSuccessful) {
                val result = Gson().fromJson(it.body().toString(), ParkList::class.java)
                result.let { list ->
                    list.applicationSystem.let { applicationSystem ->

                        applicationSystem.message.let { msg ->
                            ToastNotification.show(this, msg)
                        }

                        if (applicationSystem.code == ResponseStatus.SUCCESS){
                            setResult(ProtocolCode.RESULT_CODE)
                            finish()
                        }

                    }
                }
            }
        })

        viewModel.getReqUpdatePark().observe(this, Observer {
            if (it.isSuccessful) {
                val result = Gson().fromJson(it.body().toString(), ParkList::class.java)
                result.let { list ->
                    list.applicationSystem.let { applicationSystem ->

                        applicationSystem.message.let { msg ->
                            ToastNotification.show(this, msg)
                        }

                        if (applicationSystem.code == ResponseStatus.SUCCESS){
                            setResult(ProtocolCode.RESULT_CODE)
                            finish()
                        }

                    }
                }
            }
        })

    }

    private fun apiGetParkTypes() {
        viewModel.apiParkTypes()
    }

    private fun apiCreatePark() {
        viewModel.apiCreatePark(viewModel.getPark(), viewModel.getParkTypeSelected())
    }

    private fun apiUpdatePark() {
        viewModel.apiUpdatePark(viewModel.getPark(), viewModel.getParkTypeSelected())
    }

    override fun onClick(view: View?) {
        if (view == binding.btCreate) {
            validation()
        }
    }

}