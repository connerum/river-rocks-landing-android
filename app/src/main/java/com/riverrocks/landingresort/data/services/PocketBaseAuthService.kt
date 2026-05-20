package com.riverrocks.landingresort.data.services

import com.riverrocks.landingresort.data.models.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class PocketBaseAuthService {
    private val baseUrl = "https://db.riverrockslanding.com"
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(json)
        }
    }

    suspend fun login(username: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val response: PocketBaseAuthResponse = client.post("$baseUrl/api/collections/users/auth-with-password") {
                contentType(ContentType.Application.Json)
                setBody(JsonObject(mapOf(
                    "identity" to JsonPrimitive(username),
                    "password" to JsonPrimitive(password)
                )))
            }.body()
            Result.success(response.record.toUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(
        firstName: String,
        lastName: String,
        username: String,
        email: String,
        password: String,
        accessCode: String?,
    ): Result<User> = withContext(Dispatchers.IO) {
        try {
            val body = buildJsonObject {
                put("username", JsonPrimitive(username))
                put("email", JsonPrimitive(email))
                put("emailVisibility", JsonPrimitive(true))
                put("password", JsonPrimitive(password))
                put("passwordConfirm", JsonPrimitive(password))
                put("firstName", JsonPrimitive(firstName))
                put("lastName", JsonPrimitive(lastName))
                accessCode?.let { put("accessCode", JsonPrimitive(it)) }
            }
            val response: PocketBaseUserRecord = client.post("$baseUrl/api/collections/users/records") {
                contentType(ContentType.Application.Json)
                setBody(body)
            }.body()
            Result.success(response.toUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Serializable
data class PocketBaseAuthResponse(val token: String, val record: PocketBaseUserRecord)

@Serializable
data class PocketBaseUserRecord(
    val id: String,
    val username: String,
    val email: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val phoneNumber: String? = null,
    val accessCode: String? = null,
    val userType: String? = null,
    val resortPassActive: Boolean? = null,
    val resortPassType: String? = null,
    val resortPassExpires: String? = null,
    val resortPassGuestPasses: Int? = null,
    val resortPassDiscountPercent: Int? = null,
    val resortPassStatus: String? = null,
) {
    fun toUser() = User(
        id = id,
        username = username,
        email = email,
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phoneNumber = phoneNumber,
        accessCode = accessCode,
        userType = when (userType?.lowercase()) {
            "long_term_guest" -> ResortUserType.LONG_TERM_GUEST
            "resort_pass_member" -> ResortUserType.RESORT_PASS_MEMBER
            "work_camper" -> ResortUserType.WORK_CAMPER
            else -> ResortUserType.GUEST
        },
        resortPassActive = resortPassActive ?: false,
        resortPassType = resortPassType,
        resortPassExpires = resortPassExpires,
        resortPassGuestPasses = resortPassGuestPasses ?: 0,
        resortPassDiscountPercent = resortPassDiscountPercent ?: 0,
        resortPassStatus = resortPassStatus,
    )
}