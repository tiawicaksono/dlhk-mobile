package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.DataProvider

data class CriticsSuggestList(
    val data: CriticsSuggestData?,
    val applicationSystem: ApplicationSystem
)

data class CriticsSuggestData(
    val attribute: List<CriticsSuggest>?,
    val dataProvider: DataProvider
)

data class CriticsSuggest (
    var id: Int,
    val user_id: Int,
    var description: String,
    var user: MUser
    )
