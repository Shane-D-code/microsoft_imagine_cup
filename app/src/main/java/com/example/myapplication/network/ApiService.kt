package com.example.myapplication.network

import com.example.myapplication.model.Incident
import com.example.myapplication.model.SOS
import com.example.myapplication.model.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    // Authentication endpoints
    @POST("/api/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("/api/auth/login")
    suspend fun login(@Body credentials: LoginRequest): AuthResponse

    @GET("/api/auth/me")
    suspend fun getCurrentUser(): UserResponse

    // Incident endpoints
    @POST("/api/incidents")
    suspend fun reportIncident(@Body incident: IncidentRequest): IncidentResponse

    @GET("/api/incidents/user")
    suspend fun getMyIncidents(): IncidentListResponse

    @GET("/api/incidents/{id}")
    suspend fun getIncident(@Path("id") id: String): IncidentResponse

    // SOS endpoints
    @POST("/api/sos")
    suspend fun sendSOS(@Body sos: SOSRequest): SOSResponse

    @GET("/api/sos/user")
    suspend fun getMySOS(): SOSListResponse

    // Health check
    @GET("/health")
    suspend fun healthCheck(): HealthResponse

}

// Request models
data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(
    val name: String, 
    val email: String, 
    val password: String,
    val role: String = "USER",
    val ability: String = "NONE"
)

data class IncidentRequest(
    val type: String,
    val description: String,
    val lat: Double,
    val lng: Double,
    val image_url: String? = null
)

data class SOSRequest(
    val ability: String,
    val lat: Double,
    val lng: Double,
    val battery: Int,
    val status: String
)

// Response models
data class AuthResponse(
    val access_token: String,
    val token_type: String = "bearer",
    val user: UserResponse
)

data class UserResponse(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val ability: String
)

data class IncidentResponse(
    val id: String,
    val user_id: String,
    val type: String,
    val description: String,
    val lat: Double,
    val lng: Double,
    val status: String,
    val image_url: String?,
    val risk_score: Double?,
    val risk_level: String?,
    val created_at: String
)

data class IncidentListResponse(
    val incidents: List<IncidentResponse>,
    val total: Int,
    val page: Int,
    val page_size: Int
)

data class SOSResponse(
    val id: String,
    val user_id: String,
    val ability: String,
    val lat: Double,
    val lng: Double,
    val battery: Int,
    val status: String,
    val created_at: String
)

data class SOSListResponse(
    val sos_alerts: List<SOSResponse>,
    val total: Int,
    val page: Int,
    val page_size: Int
)

data class HealthResponse(
    val status: String,
    val service: String,
    val version: String
)
