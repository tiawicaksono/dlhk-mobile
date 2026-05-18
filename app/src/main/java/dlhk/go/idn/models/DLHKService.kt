package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem


data class DLHKServiceResponse (
    val applicationSystem: ApplicationSystem,
    var data: List<DLHKService>
    )

data class DLHKService (
    var id: Int,
    var name: String,
    var url: String
)