package dlhk.go.idn.configs

data class DataProvider (
    var total: Int?,
    var limit: Int?,
    var page: Int?,
    var current : Int?,
    var next: Int?,
    var previous: Int?
){
    companion object {
        const val PAGE_FIRST = "0"
        const val DESC = "DESC"
        const val ASC = "ASC"
    }
}