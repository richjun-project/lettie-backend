package com.richjun.dearglobe.global.exception

import org.springframework.http.HttpStatus

class NotFoundException(
    message: String,
    errorCode: ErrorCode = ErrorCode.RESOURCE_NOT_FOUND
) : CustomException(errorCode, HttpStatus.NOT_FOUND, message) 