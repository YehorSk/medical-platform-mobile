package com.yehorsk.medical_platform_mobile.core.data.network

import co.touchlab.kermit.Logger
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiErrorDto
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.core.util.ValidationErrorsDto
import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.http.content.PartData
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import kotlinx.coroutines.CancellationException

expect suspend fun <T> platformSafeCall(
    execute: suspend () -> HttpResponse,
    handleResponse: suspend (HttpResponse) -> Result<T, DataError.Remote>
): Result<T, DataError.Remote>

suspend inline fun <reified Request, reified Response: Any> HttpClient.post(
    route: String,
    body: Request,
    queryParams: Map<String, Any> = mapOf(),
    crossinline builder: HttpRequestBuilder.() -> Unit = {}
): Result<Response, DataError.Remote> {
    return safeCall {
        post {
            url(constructRoute(route))
            queryParams.forEach { (key, value) ->
                parameter(key, value)
            }
            setBody(body)
            builder()
        }
    }
}

const val UPLOAD_REQUEST_TIMEOUT_MILLIS = 180_000L
const val UPLOAD_SOCKET_TIMEOUT_MILLIS = 60_000L

// multipart/form-data POST. File uploads need longer timeouts than the client default.
// The JSON Content-Type from defaultRequest is dropped for multipart bodies in HttpClientFactory.
suspend inline fun <reified Response: Any> HttpClient.postMultipart(
    route: String,
    parts: List<PartData>,
    requestTimeoutMillis: Long = UPLOAD_REQUEST_TIMEOUT_MILLIS,
    crossinline builder: HttpRequestBuilder.() -> Unit = {}
): Result<Response, DataError.Remote> {
    return safeCall {
        post {
            url(constructRoute(route))
            timeout {
                this.requestTimeoutMillis = requestTimeoutMillis
                socketTimeoutMillis = UPLOAD_SOCKET_TIMEOUT_MILLIS
            }
            setBody(MultiPartFormDataContent(parts))
            builder()
        }
    }
}

suspend inline fun <reified Response: Any> HttpClient.get(
    route: String,
    queryParams: Map<String, Any> = mapOf(),
    crossinline builder: HttpRequestBuilder.() -> Unit = {}
): Result<Response, DataError.Remote> {
    return safeCall {
        get {
            url(constructRoute(route))
            queryParams.forEach { (key, value) ->
                parameter(key, value)
            }
            builder()
        }
    }
}

suspend inline fun <reified Response: Any> HttpClient.delete(
    route: String,
    queryParams: Map<String, Any> = mapOf(),
    crossinline builder: HttpRequestBuilder.() -> Unit = {}
): Result<Response, DataError.Remote> {
    return safeCall {
        delete {
            url(constructRoute(route))
            queryParams.forEach { (key, value) ->
                parameter(key, value)
            }
            builder()
        }
    }
}

suspend inline fun <reified Request, reified Response: Any> HttpClient.put(
    route: String,
    queryParams: Map<String, Any> = mapOf(),
    body: Request,
    crossinline builder: HttpRequestBuilder.() -> Unit = {}
): Result<Response, DataError.Remote> {
    return safeCall {
        put {
            url(constructRoute(route))
            queryParams.forEach { (key, value) ->
                parameter(key, value)
            }
            setBody(body)
            builder()
        }
    }
}

suspend inline fun <reified T> safeCall(
    noinline execute: suspend () -> HttpResponse
): Result<T, DataError.Remote> {
    return platformSafeCall(execute = execute) { response ->
        responseToResult(response)
    }
}

suspend inline fun <reified T> responseToResult(response: HttpResponse): Result<T, DataError.Remote> {
    return when (response.status.value) {
        in 200..299 -> {
            try {
                Result.Success(response.body<T>())
            } catch (e: NoTransformationFoundException) {
                Result.Failure(DataError.Remote.Status.SERIALIZATION)
            }
        }
        400 -> {
            val error = apiErrorOf(response)
            Result.Failure(
                when (error?.errorCode) {
                    "EXPIRED_RESET_CODE" -> DataError.Remote.Status.RESET_CODE_EXPIRED
                    "MEDICAL_RECORD_NOT_CHANGED" -> DataError.Remote.Status.MEDICAL_RECORD_NOT_CHANGED
                    "INVALID_SCHEDULE", "WEAK_PASSWORD" -> error.message
                        ?.let { DataError.Remote.ServerMessage(it) }
                        ?: DataError.Remote.Status.BAD_REQUEST
                    else -> DataError.Remote.Status.BAD_REQUEST
                }
            )
        }
        401 -> Result.Failure(DataError.Remote.Status.UNAUTHORIZED)
        403 -> Result.Failure(
            when (errorCodeOf(response)) {
                "DOCTOR_NOT_APPROVED" -> DataError.Remote.Status.DOCTOR_NOT_APPROVED
                else -> DataError.Remote.Status.FORBIDDEN
            }
        )
        404 -> Result.Failure(DataError.Remote.Status.NOT_FOUND)
        408 -> Result.Failure(DataError.Remote.Status.REQUEST_TIMEOUT)
        409 -> Result.Failure(
            when (errorCodeOf(response)) {
                "SCHEDULE_CONFLICTS_WITH_APPOINTMENTS" -> DataError.Remote.Status.SCHEDULE_CONFLICTS_WITH_APPOINTMENTS
                "MEDICAL_RECORD_VERSION_CONFLICT" -> DataError.Remote.Status.MEDICAL_RECORD_VERSION_CONFLICT
                "MEDICAL_RECORD_ENTERED_IN_ERROR" -> DataError.Remote.Status.MEDICAL_RECORD_ENTERED_IN_ERROR
                else -> DataError.Remote.Status.CONFLICT
            }
        )
        413 -> Result.Failure(DataError.Remote.Status.PAYLOAD_TOO_LARGE)
        422 -> {
            val errors = try {
                response.body<ValidationErrorsDto>()
            } catch (e: NoTransformationFoundException) {
                null
            }
            Result.Failure(DataError.Remote.ValidationError(errors))
        }
        429 -> Result.Failure(
            when (errorCodeOf(response)) {
                "TOO_MANY_ATTEMPTS" -> DataError.Remote.Status.RESET_CODE_TOO_MANY_ATTEMPTS
                else -> DataError.Remote.Status.TOO_MANY_REQUESTS
            }
        )
        in 500..599 -> Result.Failure(DataError.Remote.Status.SERVER_ERROR)
        else -> Result.Failure(DataError.Remote.Status.UNKNOWN)
    }
}

suspend fun errorCodeOf(response: HttpResponse): String? = apiErrorOf(response)?.errorCode

suspend fun apiErrorOf(response: HttpResponse): ApiErrorDto? {
    return try {
        response.body<ApiErrorDto>()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}

fun constructRoute(route: String): String {
    val result = when {
        route.contains(UrlConstants.BASE_URL_HTTP) -> route
        route.startsWith("/") -> "${UrlConstants.BASE_URL_HTTP}$route"
        else -> "${UrlConstants.BASE_URL_HTTP}/$route"
    }
    Logger.withTag("HttpClientExt").e { result }

    return result
}