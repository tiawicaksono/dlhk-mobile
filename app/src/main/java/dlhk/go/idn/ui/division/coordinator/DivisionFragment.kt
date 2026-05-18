package dlhk.go.idn.ui.division.coordinator

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.viewpager.widget.ViewPager
import dlhk.go.idn.R
import dlhk.go.idn.databinding.FragmentDivisionBinding

class DivisionFragment : Fragment() {
    private lateinit var bind : FragmentDivisionBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bind = DataBindingUtil.inflate(inflater,R.layout.fragment_division, container, false)
        bind.activity = this
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bind.viewPager.adapter =
            DivisionTabAdapter(
                childFragmentManager,
                requireActivity()
            )
        bind.viewPager.addOnPageChangeListener(object : ViewPager.SimpleOnPageChangeListener(){
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> { // Open
                        openFragment = (bind.viewPager.adapter?.instantiateItem(bind.viewPager, position) as? DivisionOpenFragment)
                    }
                    1 -> { // Process
                        doFragment = (bind.viewPager.adapter?.instantiateItem(bind.viewPager, position) as? DivisionDoFragment)
                    }
                    2 -> { // Done
                        doneFragment = (bind.viewPager.adapter?.instantiateItem(bind.viewPager, position) as? DivisionDoneFragment)
                    }
                }
            }
        })
        bind.viewPager.offscreenPageLimit = 3
        bind.tabs.setupWithViewPager(bind.viewPager)
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            DivisionFragment().apply {
                arguments = Bundle().apply {}
            }

        const val FROM_OPEN = "O"
        const val FROM_PROCESS = "P"
        const val FROM_DONE = "D"
        var openFragment: DivisionOpenFragment? = null
        var doFragment: DivisionDoFragment? = null
        var doneFragment: DivisionDoneFragment? = null
    }
}