package dlhk.go.idn.utils

class ValidationUtils {

    companion object {
        fun isValidEmail(value: String)  : Boolean {
            return android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches()
        }
        fun isValidLengthNik(value: String) : Boolean {
            return value.length == 16
        }
    }
}