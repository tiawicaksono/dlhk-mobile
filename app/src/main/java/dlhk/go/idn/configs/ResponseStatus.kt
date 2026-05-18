package dlhk.go.idn.configs

class ResponseStatus {
    companion object {
        const val SUCCESS = 0;
        const val ERROR = 1;
        const val UNAUTHORIZED = 2;
        const val DATABASE_ERROR = 3;
        const val VALIDATION_ERROR = 4;
        const val MAINTENANCE = 5;
    }
}