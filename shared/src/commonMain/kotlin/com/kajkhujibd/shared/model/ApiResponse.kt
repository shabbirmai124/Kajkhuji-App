package com.kajkhujibd.shared.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val error: ApiErrorPayload? = null,
    val requestId: String? = null,
    val timestampUtc: String? = null
) {
    companion object {
        fun <T> ok(data: T, requestId: String? = null, timestampUtc: String? = null): ApiResponse<T> =
            ApiResponse(success = true, data = data, error = null, requestId = requestId, timestampUtc = timestampUtc)

        fun <T> fail(
            code: String,
            messageEn: String,
            messageBn: String,
            fieldErrors: Map<String, String> = emptyMap(),
            requestId: String? = null
        ): ApiResponse<T> = ApiResponse(
            success = false,
            data = null,
            error = ApiErrorPayload(code, messageEn, messageBn, fieldErrors),
            requestId = requestId
        )
    }
}

@Serializable
data class ApiErrorPayload(
    val code: String,
    val messageEn: String,
    val messageBn: String,
    val fieldErrors: Map<String, String> = emptyMap()
)

@Serializable
data class PaginatedResponse<T>(
    val items: List<T>,
    val totalCount: Long,
    val page: Int,
    val pageSize: Int,
    val hasMore: Boolean
)

sealed class AppError(open val messageEn: String, open val messageBn: String) {
    data class NetworkError(
        override val messageEn: String = "Network unavailable",
        override val messageBn: String = "নেটওয়ার্ক পাওয়া যাচ্ছে না"
    ) : AppError(messageEn, messageBn)

    data class UnauthorizedError(
        override val messageEn: String = "Session expired, please sign in again",
        override val messageBn: String = "সেশন শেষ হয়েছে, অনুগ্রহ করে আবার লগইন করুন"
    ) : AppError(messageEn, messageBn)

    data class ForbiddenError(
        override val messageEn: String = "Access denied",
        override val messageBn: String = "অনুমতি নেই"
    ) : AppError(messageEn, messageBn)

    data class ValidationError(
        override val messageEn: String,
        override val messageBn: String,
        val fields: Map<String, String> = emptyMap()
    ) : AppError(messageEn, messageBn)

    data class RateLimitError(
        val retryAfterSeconds: Long,
        override val messageEn: String = "Too many requests. Please wait $retryAfterSeconds seconds.",
        override val messageBn: String = "অনেক বেশি অনুরোধ। অনুগ্রহ করে $retryAfterSeconds সেকেন্ড অপেক্ষা করুন।"
    ) : AppError(messageEn, messageBn)

    data class IntegrityError(
        override val messageEn: String = "Device integrity check failed",
        override val messageBn: String = "ডিভাইস নিরাপত্তা যাচাই ব্যর্থ হয়েছে"
    ) : AppError(messageEn, messageBn)

    data class ConflictError(
        override val messageEn: String,
        override val messageBn: String
    ) : AppError(messageEn, messageBn)

    data class NotFoundError(
        override val messageEn: String = "Resource not found",
        override val messageBn: String = "তথ্য পাওয়া যায়নি"
    ) : AppError(messageEn, messageBn)

    data class CryptoError(
        override val messageEn: String,
        override val messageBn: String
    ) : AppError(messageEn, messageBn)

    data class ServerError(
        val httpStatus: Int,
        override val messageEn: String,
        override val messageBn: String
    ) : AppError(messageEn, messageBn)
}
