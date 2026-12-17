package cl.duoc.clorocontrol.data.remote

import cl.duoc.clorocontrol.data.preferences.SessionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.Response

/** Adjunta el JWT guardado en DataStore a las solicitudes de los servicios propios. */
class BearerTokenInterceptor(
    private val sessionStore: SessionStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking {
            withContext(Dispatchers.IO) { sessionStore.token.first() }
        }
        val request = chain.request().newBuilder().apply {
            if (!token.isNullOrBlank()) {
                header("Authorization", "Bearer $token")
            }
            header("Accept", "application/json")
        }.build()
        return chain.proceed(request)
    }
}
