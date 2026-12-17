package cl.duoc.clorocontrol.data.remote

import cl.duoc.clorocontrol.data.remote.dto.AuthResponseDto
import cl.duoc.clorocontrol.data.remote.dto.LoginRequestDto
import cl.duoc.clorocontrol.data.remote.dto.RemoteUserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface UserApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @GET("auth/me")
    suspend fun me(): RemoteUserDto
}
