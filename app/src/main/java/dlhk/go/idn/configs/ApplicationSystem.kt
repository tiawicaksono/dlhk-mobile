package dlhk.go.idn.configs

data class ApplicationSystem (
    var code: Int,
    var message: String
) {
    companion object {
        fun success(code: Int): Boolean {
            return code == ResponseStatus.SUCCESS
        }
    }
}