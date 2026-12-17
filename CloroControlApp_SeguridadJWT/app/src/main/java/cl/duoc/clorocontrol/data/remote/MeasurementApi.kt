package cl.duoc.clorocontrol.data.remote

import cl.duoc.clorocontrol.data.remote.dto.MeasurementRequestDto
import cl.duoc.clorocontrol.data.remote.dto.MeasurementResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MeasurementApi {
    @GET("measurements")
    suspend fun getAll(): List<MeasurementResponseDto>

    @GET("measurements/{clientId}")
    suspend fun getByClientId(@Path("clientId") clientId: String): MeasurementResponseDto

    @POST("measurements")
    suspend fun create(@Body request: MeasurementRequestDto): MeasurementResponseDto

    @PUT("measurements/{clientId}")
    suspend fun update(
        @Path("clientId") clientId: String,
        @Body request: MeasurementRequestDto
    ): MeasurementResponseDto

    @DELETE("measurements/{clientId}")
    suspend fun delete(@Path("clientId") clientId: String)
}
