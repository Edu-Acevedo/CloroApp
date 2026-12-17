package cl.duoc.clorocontrol.data.remote

import cl.duoc.clorocontrol.data.remote.dto.CorrectiveActionRequestDto
import cl.duoc.clorocontrol.data.remote.dto.CorrectiveActionResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CorrectiveActionApi {
    @GET("actions")
    suspend fun getAll(): List<CorrectiveActionResponseDto>

    @GET("actions/{clientId}")
    suspend fun getByClientId(@Path("clientId") clientId: String): CorrectiveActionResponseDto

    @POST("actions")
    suspend fun create(@Body request: CorrectiveActionRequestDto): CorrectiveActionResponseDto

    @PUT("actions/{clientId}")
    suspend fun update(
        @Path("clientId") clientId: String,
        @Body request: CorrectiveActionRequestDto
    ): CorrectiveActionResponseDto

    @DELETE("actions/{clientId}")
    suspend fun delete(@Path("clientId") clientId: String)
}
