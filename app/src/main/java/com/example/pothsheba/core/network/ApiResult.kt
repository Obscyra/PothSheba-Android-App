package com.example.pothsheba.core.network

import com.example.pothsheba.data.model.ApiErrorResponse
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import kotlin.coroutines.cancellation.CancellationException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(
        val message: String,
        val statusCode: Int? = null,
        val fieldErrors: Map<String, String> = emptyMap()
    ) : ApiResult<Nothing>()
}

object ApiResponseHandler {
    private val gson = Gson()

    suspend fun <T> safeCall(
        onUnauthorized: (suspend () -> Unit)? = null,
        call: suspend () -> Response<T>
    ): ApiResult<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error("Empty response from server.", response.code())
                }
            } else {
                if (response.code() == 401) {
                    onUnauthorized?.invoke()
                }
                val rawError = response.errorBody()?.string()
                val parsed = parseError(rawError)
                ApiResult.Error(
                    message = parsed?.error?.takeIf { it.isNotBlank() }
                        ?: defaultHttpMessage(response.code()),
                    statusCode = response.code(),
                    fieldErrors = parsed?.fieldErrors ?: emptyMap()
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            ApiResult.Error("Server timed out or is waking up. Please try again.")
        } catch (e: UnknownHostException) {
            ApiResult.Error("Cannot resolve server address. Check internet connection or server URL.")
        } catch (e: ConnectException) {
            ApiResult.Error("Could not connect to server. Ensure the server is running and reachable.")
        } catch (e: SSLException) {
            ApiResult.Error("Secure TLS/SSL connection failed. Check server URL scheme (http vs https).")
        } catch (e: IOException) {
            ApiResult.Error("Network connection interrupted. Please check your internet and retry.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Unexpected error occurred.")
        }
    }

    private fun parseError(raw: String?): ApiErrorResponse? {
        if (raw.isNullOrBlank()) return null
        return try {
            gson.fromJson(raw, ApiErrorResponse::class.java)
        } catch (_: Exception) {
            null
        }
    }

    private fun defaultHttpMessage(code: Int): String = when (code) {
        400 -> "Please check your input fields."
        401 -> "Session expired. Please sign in again."
        403 -> "You do not have permission for this action."
        404 -> "Requested record was not found."
        409 -> "This record already exists."
        422 -> "Submitted photo or details did not pass validation."
        in 500..599 -> "Server is temporarily unavailable. Please retry."
        else -> "Request failed (HTTP $code)."
    }
}
