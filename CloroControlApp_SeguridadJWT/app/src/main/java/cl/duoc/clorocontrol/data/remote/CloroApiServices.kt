package cl.duoc.clorocontrol.data.remote

import cl.duoc.clorocontrol.BuildConfig
import cl.duoc.clorocontrol.data.preferences.SessionStore
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Contiene los cuatro clientes Retrofit usados por la aplicación. */
data class CloroApiServices(
    val measurements: MeasurementApi,
    val actions: CorrectiveActionApi,
    val users: UserApi,
    val external: ExternalApi
)

object CloroApiServicesFactory {
    fun create(sessionStore: SessionStore): CloroApiServices {
        val authenticatedClient = OkHttpClient.Builder()
            .addInterceptor(BearerTokenInterceptor(sessionStore))
            .build()
        val publicClient = OkHttpClient.Builder().build()

        fun retrofit(baseUrl: String, client: OkHttpClient): Retrofit =
            Retrofit.Builder()
                .baseUrl(baseUrl.ensureTrailingSlash())
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

        return CloroApiServices(
            measurements = retrofit(BuildConfig.MEASUREMENTS_BASE_URL, authenticatedClient)
                .create(MeasurementApi::class.java),
            actions = retrofit(BuildConfig.ACTIONS_BASE_URL, authenticatedClient)
                .create(CorrectiveActionApi::class.java),
            users = retrofit(BuildConfig.USERS_BASE_URL, authenticatedClient)
                .create(UserApi::class.java),
            // JSONPlaceholder no recibe el JWT de nuestra aplicación.
            external = retrofit(BuildConfig.EXTERNAL_API_BASE_URL, publicClient)
                .create(ExternalApi::class.java)
        )
    }

    private fun String.ensureTrailingSlash(): String =
        if (endsWith('/')) this else "$this/"
}
