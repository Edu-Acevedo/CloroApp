package cl.duoc.clorocontrol.data.repository

import cl.duoc.clorocontrol.data.remote.ExternalApi
import cl.duoc.clorocontrol.data.remote.dto.ExternalPostDto

/** Repository de datos externos solicitado para practicar Retrofit y MVVM. */
class ExternalPostsRepository(
    private val externalApi: ExternalApi
) {
    suspend fun getPosts(): List<ExternalPostDto> = externalApi.getPosts()
}
