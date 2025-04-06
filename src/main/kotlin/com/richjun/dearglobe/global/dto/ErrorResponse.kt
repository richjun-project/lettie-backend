package com.richjun.dearglobe.global.dto

import com.richjun.dearglobe.global.exception.ErrorCode
import org.springframework.validation.BindingResult
import java.time.LocalDateTime

data class ErrorResponse(
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val status: Int,
    val code: String,
    val message: String,
    val errors: List<FieldError>? = null
) {
    companion object {
        fun of(errorCode: ErrorCode, status: Int): ErrorResponse {
            return ErrorResponse(
                status = status,
                code = errorCode.code,
                message = errorCode.message
            )
        }

        fun of(errorCode: ErrorCode, status: Int, message: String): ErrorResponse {
            return ErrorResponse(
                status = status,
                code = errorCode.code,
                message = message
            )
        }

        fun of(errorCode: ErrorCode, status: Int, bindingResult: BindingResult): ErrorResponse {
            return ErrorResponse(
                status = status,
                code = errorCode.code,
                message = errorCode.message,
                errors = FieldError.of(bindingResult)
            )
        }
    }
}

data class FieldError(
    val field: String,
    val value: String?,
    val reason: String?
) {
    companion object {
        fun of(bindingResult: BindingResult): List<FieldError> {
            return bindingResult.fieldErrors.map {
                FieldError(
                    field = it.field,
                    value = it.rejectedValue?.toString(),
                    reason = it.defaultMessage
                )
            }
        }
    }
} 