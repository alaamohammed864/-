package com.example.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

data class HealthResponse(val status: String, val engine: String?)

data class AuthRequest(
    val email: String,
    val password: String,
    val full_name_ar: String? = null,
)

data class AuthResponse(
    val token: String?,
    val role: String?,
    val error: String? = null,
)

data class RemoteQuestionsResponse(
    val count: Int,
    val items: List<Map<String, Any?>> = emptyList(),
)

interface IraqiEduApiService {
    @GET("/api/v1/health")
    suspend fun health(): HealthResponse

    @POST("/api/v1/auth/login")
    suspend fun login(@Body request: AuthRequest): AuthResponse

    @POST("/api/v1/auth/register")
    suspend fun register(@Body request: AuthRequest): AuthResponse

    @GET("/api/v1/questions")
    suspend fun getQuestions(
        @Query("grade") gradeCode: String? = null,
        @Query("subject") subjectCode: String? = null,
        @Query("year") year: Int? = null,
        @Query("round") roundCode: String? = null,
        @Query("q") query: String? = null,
    ): RemoteQuestionsResponse
}
