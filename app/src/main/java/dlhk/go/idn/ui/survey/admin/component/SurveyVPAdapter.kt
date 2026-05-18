package dlhk.go.idn.ui.survey.admin.component

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import dlhk.go.idn.ui.survey.admin.critics_suggest.SurveyCriticsSuggestFragment
import dlhk.go.idn.ui.survey.admin.question.SurveyQuestionFragment
import dlhk.go.idn.ui.survey.admin.result.SurveyResultFragment

class SurveyVPAdapter(fm: FragmentManager): FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
    private lateinit var currentFragment: Fragment
    private val pages = listOf(
        SurveyResultFragment(),
        SurveyCriticsSuggestFragment()
//        SurveyQuestionFragment()
    )

    override fun getItem(position: Int): Fragment {
        return pages[position]
    }

    override fun getCount(): Int {
        return pages.size
    }

    fun getSurveyResultFragment(): SurveyResultFragment {
        return pages[0] as SurveyResultFragment
    }

    fun getSurveyCriticsSuggestFragment(): SurveyCriticsSuggestFragment {
        return pages[1] as SurveyCriticsSuggestFragment
    }

    fun getSurveyQuestionFragment(): SurveyQuestionFragment {
        return pages[2] as SurveyQuestionFragment
    }

}