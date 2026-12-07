package cl.esucar.tutorvirtual.data.remote

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    // Microservicio desplegado en Render (HTTPS). Debe terminar con "/".
    const val BASE_URL = "https://tutorvirtual-api.onrender.com/"

    // El plan gratuito de Render duerme el servicio tras un rato sin uso: la primera
    // llamada puede tardar ~50 s, por eso los tiempos de espera son largos.
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}