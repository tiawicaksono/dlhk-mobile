package dlhk.go.idn.ui.division.coordinator

import android.app.Activity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import dlhk.go.idn.R

class DivisionTabAdapter(fm: FragmentManager, val activity: Activity): FragmentPagerAdapter(fm) {
    private val pages = listOf(
        DivisionOpenFragment(),
        DivisionDoFragment(),
        DivisionDoneFragment()
    )
    override fun getItem(position: Int): Fragment {
        return pages[position] as Fragment
    }

    override fun getCount(): Int {
        return pages.size
    }

    override fun getPageTitle(position: Int): CharSequence? {
        return when(position) {
            0 -> activity.getString(R.string.tab_division_open)
            1 -> activity.getString(R.string.tab_division_do)
            else -> activity.getString(R.string.tab_division_done)
        }
    }
}