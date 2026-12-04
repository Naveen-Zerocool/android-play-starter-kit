package {{PACKAGE}}.core.network

import retrofit2.http.GET
import {{PACKAGE}}.core.network.model.NetworkItem

/** Retrofit API. Base URL comes from BuildConfig.API_BASE_URL (secrets.properties). */
interface ItemApi {
    @GET("items")
    suspend fun getItems(): List<NetworkItem>
}
