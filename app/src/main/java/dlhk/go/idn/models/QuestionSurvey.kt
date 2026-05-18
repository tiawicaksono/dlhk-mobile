package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.DataProvider

data class QuestionSurveyList (
    var applicationSystem: ApplicationSystem,
    var data: QuestionSurveyData
)

data class QuestionSurveyData(
    var attribute: List<QuestionSurvey>,
    var dataProvider: DataProvider
)

data class QuestionSurvey (
    var id: Int,
    var code: Int,
    var question: String,
    var answer_flag: Int,
    var answers: MutableList<QuestionSurveyAnswer>
)

data class QuestionSurveyAnswer (
    var id: Int,
    var code: Int,
    var flag: Int,
    var answer: String,
    var selected: Boolean,
    val total_poll: Int
)

