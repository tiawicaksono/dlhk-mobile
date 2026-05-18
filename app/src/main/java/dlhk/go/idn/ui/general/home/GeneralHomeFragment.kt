package dlhk.go.idn.ui.general.home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.component.ToastNotification
import dlhk.go.idn.configs.ApplicationConfig
import dlhk.go.idn.configs.ResponseStatus
import dlhk.go.idn.configs.SessionManager
import dlhk.go.idn.databinding.GeneralHomeFragmentBinding
import dlhk.go.idn.models.GeneralHome
import dlhk.go.idn.models.GeneralHomeMenu
import dlhk.go.idn.models.Information
import dlhk.go.idn.models.InformationList
import dlhk.go.idn.ui.complaint.CreateComplaintActivity
import dlhk.go.idn.ui.dlhk_respon.DLHKResponActivity
import dlhk.go.idn.ui.dlhk_service.DLHKServiceActivity
import dlhk.go.idn.ui.general.MainGeneralActivity
import dlhk.go.idn.ui.general.home.component.GeneralHomeAdapter
import dlhk.go.idn.ui.general.home.component.GeneralHomeListener
import dlhk.go.idn.ui.general.home.component.GeneralHomeViewModel
import dlhk.go.idn.ui.information.AboutUsActivity
import dlhk.go.idn.ui.information.ContactUsActivity
import dlhk.go.idn.ui.information.InformationActivity
import dlhk.go.idn.ui.information.InformationDetailActivity
import dlhk.go.idn.ui.park.ParkListActivity
import dlhk.go.idn.ui.survey.WelcomeSurveyActivity
import retrofit2.Response


class GeneralHomeFragment : Fragment() {
    private lateinit var binding: GeneralHomeFragmentBinding
    private lateinit var generalHomeAdapter: GeneralHomeAdapter
    private var generaHomeList: MutableList<GeneralHome> = mutableListOf()
    private var highlightList: MutableList<Information> = mutableListOf()
    private var menus: MutableList<GeneralHomeMenu> = mutableListOf()
    private var newsList: MutableList<Information> = mutableListOf()
    private var reqType = ""

    companion object {
        const val REQ_HIGHLIGHT = "H"
        const val REQ_NEWS = "N"
        fun newInstance() = GeneralHomeFragment()
    }

    private lateinit var viewModel: GeneralHomeViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(requireContext()),
            R.layout.general_home_fragment,
            container,
            false
        )
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(GeneralHomeViewModel::class.java)
        init()
    }

    private fun init() {
        viewModel.setActivity(requireActivity())
        initSwipe()
        initRecyclerView()
        observe()
        reqType = REQ_HIGHLIGHT
        viewModel.apiGetHighlight()
    }

    private fun initSwipe() {
        binding.swipeContainer.setOnRefreshListener {
            viewModel.apiGetHighlight()
        }
    }

    private fun initRecyclerView() {
        generalHomeAdapter = GeneralHomeAdapter(
            SessionManager.getUser(requireActivity()),
            generaHomeList, childFragmentManager, false, object : GeneralHomeListener {
                override fun onItemHighlightClick(item: Information, position: Int) {
                    item.link.let {
                        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(it))
                        startActivity(browserIntent)
                    }

                }

                override fun onMenuCLick(item: GeneralHomeMenu) {
                    when (item.id) {
                        GeneralHomeMenu.ID_DLHK_RESPON -> {
                            val browserIntent = Intent(requireContext(), DLHKResponActivity::class.java)
                            startActivity(browserIntent)
                        }
                        GeneralHomeMenu.ID_TAMAN -> {
                            val browserIntent = Intent(requireContext(), ParkListActivity::class.java)
                            startActivity(browserIntent)
                        }
                        GeneralHomeMenu.ID_PROFILE -> {
                            val browserIntent = Intent(requireContext(), AboutUsActivity::class.java)
                            startActivity(browserIntent)
                        }
                        GeneralHomeMenu.ID_DLHK_SIAGA -> {
                            val browserIntent = Intent(requireContext(), ContactUsActivity::class.java)
                            startActivity(browserIntent)
                        }
                        GeneralHomeMenu.ID_DLHK_LACAK -> {
                            (activity as MainGeneralActivity).trackClick()
                        }
                        GeneralHomeMenu.ID_LAYANAN -> {
                            val intent = Intent(requireContext(), DLHKServiceActivity::class.java)
                            startActivity(intent)
                        }
                        GeneralHomeMenu.ID_DLHK_SURVEY -> {
//                            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(ApplicationConfig.SURVEY_SKM_URL))
//                            startActivity(browserIntent)
                            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(
                                ApplicationConfig.SURVEY_SKM_URL))
                            startActivity(browserIntent)
                        }
                        GeneralHomeMenu.ID_LAPOR_VIDEO -> {
                            val intent = Intent(requireContext(), CreateComplaintActivity::class.java)
                            intent.putExtra("action", CreateComplaintActivity.ACTION_VIDEO)
                            requireContext().startActivity(intent)
                        }
                    }
                }

                override fun onSeeAllNewsClick() {
                    val browserIntent = Intent(requireContext(), InformationActivity::class.java)
                    startActivity(browserIntent)
                }

                override fun onItemNewsClick(item: Information, position: Int) {
                    val intent = Intent(requireContext(), InformationDetailActivity::class.java)
                    item.media.let {
                        if (it.size > 0) {
                            intent.putExtra("imgName",it[0].nama)
                        }
                    }

                    intent.putExtra("title", item.judul)
                    intent.putExtra("description", item.deskripsi)
                    startActivity(intent)
                }

            })

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = generalHomeAdapter
        }

        generaHomeList.add(
            0, GeneralHome(
                0,
                GeneralHome.TYPE_WELCOME,
                mutableListOf(),
                mutableListOf(),
                mutableListOf()
            )
        )
        generaHomeList.add(
            1, GeneralHome(
                1,
                GeneralHome.TYPE_HIGHLIGHT,
                highlightList,
                mutableListOf(),
                mutableListOf()
            )
        )
        generaHomeList.add(
            2, GeneralHome(
                2,
                GeneralHome.TYPE_MENUS,
                mutableListOf(),
                viewModel.getMenus(),
                mutableListOf()
            )
        )
        generaHomeList.add(
            3, GeneralHome(
                3,
                GeneralHome.TYPE_NEWS,
                mutableListOf(),
                mutableListOf(),
                newsList
            )
        )

        generalHomeAdapter.notifyDataSetChanged()
    }

    private fun observe() {
        viewModel.getLoading().observe(viewLifecycleOwner, Observer {
            if (binding.swipeContainer.isRefreshing) binding.swipeContainer.isRefreshing = false
        })

        viewModel.getSuccess().observe(viewLifecycleOwner, Observer {
            if (reqType == REQ_HIGHLIGHT) {
                highlightResponse(it)
                reqType = REQ_NEWS
                viewModel.apiGetNews()
            } else if (reqType == REQ_NEWS) {
                reqType = ""
                newsResponse(it)
            }
        })

        viewModel.getError().observe(viewLifecycleOwner, Observer {

        })
    }

    /*Requested Response*/

    private fun highlightResponse(response: Response<JsonObject>) {
        if (response.isSuccessful) {
            val result = Gson().fromJson(response.body().toString(), InformationList::class.java)
            result.let { list ->
                list?.applicationSystem.let { applicationSystem ->
                    if (applicationSystem?.code == ResponseStatus.SUCCESS){
                        list?.data?.attribute?.let {
                            highlightList.clear()
                            highlightList.addAll(it)
                            generaHomeList.forEachIndexed { index, generalHome ->
                                if (generalHome.type == GeneralHome.TYPE_HIGHLIGHT) {
                                    generaHomeList[index].highlights = highlightList
                                    generalHomeAdapter.notifyItemChanged(index)
                                    return@forEachIndexed
                                }
                            }
                        }
                    } else applicationSystem?.message?.let {
                        ToastNotification.show(requireActivity(), it)
                    }
                }
            }
        }
    }

    private fun newsResponse(response: Response<JsonObject>) {
        if (response.isSuccessful) {
            val result = Gson().fromJson(response.body().toString(), InformationList::class.java)
            result.let { list ->
                list?.applicationSystem.let { applicationSystem ->
                    if (applicationSystem?.code == ResponseStatus.SUCCESS){
                        list?.data?.attribute?.let {
                            newsList.clear()
                            newsList.addAll(it)
                            generaHomeList.forEachIndexed { index, generalHome ->
                                if (generalHome.type == GeneralHome.TYPE_NEWS) {
                                    generaHomeList[index].news = newsList
                                    generalHomeAdapter.notifyItemChanged(index)
                                    return@forEachIndexed
                                }
                            }
                        }
                    } else applicationSystem?.message?.let {
                        ToastNotification.show(requireActivity(), it)
                    }
                }
            }
        }
    }

}