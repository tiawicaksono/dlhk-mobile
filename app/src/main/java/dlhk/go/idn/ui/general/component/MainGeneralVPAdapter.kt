package dlhk.go.idn.ui.general.component

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import dlhk.go.idn.ui.general.home.GeneralHomeFragment
import dlhk.go.idn.ui.general.notificaiton.GeneralNotificationFragment
import dlhk.go.idn.ui.general.profile.GeneralProfileFragment
import dlhk.go.idn.ui.general.trace.GeneralTraceFragment

class MainGeneralVPAdapter(fm: FragmentManager): FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
    private lateinit var currentFragment: Fragment
    private val pages = listOf(
        GeneralHomeFragment(),
        GeneralTraceFragment(),
        GeneralNotificationFragment(),
        GeneralProfileFragment()
    )

    override fun getItem(position: Int): Fragment {
        return pages[position]
    }

    override fun getCount(): Int {
        return pages.size
    }

    fun getGeneralHomeFragment(): GeneralHomeFragment {
        return pages[0] as GeneralHomeFragment
    }

    fun getGeneralTraceFragment(): GeneralTraceFragment {
        return pages[1] as GeneralTraceFragment
    }

    fun getGeneralNotificationFragment(): GeneralNotificationFragment {
        return pages[2] as GeneralNotificationFragment
    }

    fun getGeneralProfileFragment(): GeneralProfileFragment {
        return pages[3] as GeneralProfileFragment
    }

}