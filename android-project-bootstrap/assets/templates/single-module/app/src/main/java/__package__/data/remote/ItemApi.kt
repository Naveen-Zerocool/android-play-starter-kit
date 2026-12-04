package {{PACKAGE}}.data.remote

import retrofit2.http.GET

/** Retrofit API. Base URL comes from BuildConfig.API_BASE_URL (secrets.properties). */
interface ItemApi {
    @GET("items")
    suspend fun getItems(): List<NetworkItem>
}
