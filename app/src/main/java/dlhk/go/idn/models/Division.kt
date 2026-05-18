package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem

data class Division (
    var applicationSystem: ApplicationSystem?,
    var data: MutableList<DivisionData>?
)

class DivisionData (
    var id: Int,
    var code: String,
    var name: String,
    var checked: Boolean
)