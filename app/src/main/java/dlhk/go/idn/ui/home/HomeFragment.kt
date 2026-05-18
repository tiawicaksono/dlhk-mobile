package dlhk.go.idn.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.ui.gallery.GalleryActivity
import dlhk.go.idn.ui.information.ContactUsActivity
import dlhk.go.idn.ui.information.InformationActivity
import dlhk.go.idn.ui.information.AboutUsActivity
import dlhk.go.idn.ui.complaint.CreateComplaintActivity
import dlhk.go.idn.ui.monitoring.MonitorPengaduanActivity

class HomeFragment : Fragment() {

    private lateinit var homeViewModel: HomeViewModel
    private lateinit var rvHome: RecyclerView
    private var homeMenu: MutableList<HomeMenu> = mutableListOf()
    private var homeAdapter: HomeAdapter? = null
    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        homeViewModel =
                ViewModelProviders.of(this).get(HomeViewModel::class.java)
        val root = inflater.inflate(R.layout.fragment_home, container, false)
        rvHome = root.findViewById(R.id.rv_home)
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setMenus()
        setMenuAdapter()
    }

    private fun setMenuAdapter(){
        if (homeAdapter == null) {
            homeAdapter = HomeAdapter(
                homeMenu,
                requireContext(),
                object : HomeListener {
                    override fun onItemClick(homeMenu: HomeMenu) {
                        when (homeMenu.id) {
                            HomeMenu.TIPE_PENGADUAN -> {
                                bukaPengaduan()
                            }
                            HomeMenu.TIPE_MONITOR_PENGADUAN -> {
                                bukaMonitorPengaduan()
                            }
                            HomeMenu.TIPE_INFORMASI -> {
                                bukaInformasi()
                            }
                            HomeMenu.TIPE_HUBUNGI_KAMI -> {
                                bukaHubungiKami()
                            }
                            HomeMenu.TIPE_TENTANG_KAMI -> {
                                bukaTentangKami()
                            }
                            HomeMenu.TIPE_GALERI -> {
                                bukaGaleri()
                            }
                        }
                    }
                }
            )
            rvHome.layoutManager = LinearLayoutManager(requireContext())
            rvHome.layoutManager = GridLayoutManager(requireContext(), 2)
            rvHome.adapter = homeAdapter
        }
    }

    private fun setMenus() {
        homeMenu.add(HomeMenu(HomeMenu.TIPE_PENGADUAN , R.drawable.plus, R.color.colorMenuPengaduan, requireContext().getString(R.string.pengaduan)))
        homeMenu.add(HomeMenu(HomeMenu.TIPE_MONITOR_PENGADUAN , R.drawable.monitor, R.color.colorMenuMonitoring, requireContext().getString(R.string.monitor_pengaduan)))
        homeMenu.add(HomeMenu(HomeMenu.TIPE_INFORMASI , R.drawable.info, R.color.colorMenuInfo, requireContext().getString(R.string.informasi)))
        homeMenu.add(HomeMenu(HomeMenu.TIPE_HUBUNGI_KAMI , R.drawable.contact_us, R.color.colorMenuHubungiKami, requireContext().getString(R.string.hubungi_kami)))
        homeMenu.add(HomeMenu(HomeMenu.TIPE_TENTANG_KAMI , R.drawable.user, R.color.colorMenuTentangKami, requireContext().getString(R.string.tentang_kami)))
        homeMenu.add(HomeMenu(HomeMenu.TIPE_GALERI , R.drawable.gallery, R.color.colorMenuGaleri, requireContext().getString(R.string.galeri)))
    }

    private fun bukaPengaduan() {
        val intent = Intent(context, CreateComplaintActivity::class.java)
        startActivity(intent)
    }

    private fun bukaMonitorPengaduan() {
        val intent = Intent(context, MonitorPengaduanActivity::class.java)
        startActivity(intent)
    }

    private fun bukaInformasi() {
        val intent = Intent(context, InformationActivity::class.java)
        startActivity(intent)
    }

    private fun bukaHubungiKami() {
        val intent = Intent(context, ContactUsActivity::class.java)
        startActivity(intent)
    }

    private fun bukaTentangKami() {
        val intent = Intent(context, AboutUsActivity::class.java)
        startActivity(intent)
    }

    private fun bukaGaleri() {
        val intent = Intent(context, GalleryActivity::class.java)
        startActivity(intent)
    }
}