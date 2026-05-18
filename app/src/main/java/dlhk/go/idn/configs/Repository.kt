package dlhk.go.idn.configs

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object Repository {
    fun create(): Services {
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
        val httpClient = OkHttpClient.Builder()
        if (ApplicationConfig.DEBUG!!) httpClient.addInterceptor(loggingInterceptor)
        val retrofit = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(ApplicationConfig.API_URL)
            .client(httpClient.build())
            .build()
        return retrofit.create(Services::class.java)
    }

    fun global(baseUrl: String): Services {
        val retrofit = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(baseUrl)
            .build()
        return retrofit.create(Services::class.java)
    }

}