package com.example.psiconnect.data.remote.api

import com.example.psiconnect.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface PsiConnectApiService {

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("cadastro")
    suspend fun cadastro(@Body request: CadastroRequest): Response<ApiResponseDto<UsuarioDto>>

    @GET("consultas")
    suspend fun listarConsultas(): Response<ApiResponseDto<List<ConsultaDto>>>

    @POST("consulta/new")
    suspend fun criarConsulta(@Body request: NovaConsultaRequest): Response<ApiResponseDto<ConsultaDto>>

    @PUT("consulta/{id}")
    suspend fun atualizarConsulta(
        @Path("id") id: Long,
        @Body request: AtualizarStatusRequest
    ): Response<ApiResponseDto<ConsultaDto>>

    @DELETE("consulta/{id}")
    suspend fun removerConsulta(@Path("id") id: Long): Response<ApiResponseDto<Unit>>

    @GET("horarios")
    suspend fun listarHorarios(@Query("data") data: String? = null): Response<ApiResponseDto<List<HorarioDto>>>

    @POST("horario/new")
    suspend fun criarHorario(@Body request: NovoHorarioRequest): Response<ApiResponseDto<HorarioDto>>

    @DELETE("horario/{id}")
    suspend fun removerHorario(@Path("id") id: Long): Response<ApiResponseDto<Unit>>
}
