package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem

data class SurveyResultList (
    var applicationSystem: ApplicationSystem,
    var data: List<SurveyResult>
)

data class SurveyResult(
    var code: Int,
    var question: String,
    var answers: List<QuestionSurveyAnswer>

)
