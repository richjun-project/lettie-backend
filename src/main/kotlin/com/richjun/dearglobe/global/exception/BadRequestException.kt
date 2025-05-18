package com.richjun.dearglobe.global.exception

class BadRequestException(
    message: String,
    val errorCode: ErrorCode
) : RuntimeException(message) 