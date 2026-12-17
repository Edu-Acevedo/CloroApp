package cl.duoc.clorocontrol.data.remote

import cl.duoc.clorocontrol.data.remote.dto.ExternalPostDto
import retrofit2.http.GET

interface ExternalApi {
    @GET("posts")
    suspend fun getPosts(): List<ExternalPostDto>
}
