package cl.esucar.tutorvirtual.data.remote

import retrofit2.http.GET

/** Endpoints del microservicio tutorvirtual-api. */
interface ApiService {
    @GET("api/content")
    suspend fun getContent(): ContentDto
}