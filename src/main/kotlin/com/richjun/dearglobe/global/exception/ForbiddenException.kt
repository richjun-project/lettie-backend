package com.richjun.dearglobe.global.exception

import org.springframework.http.HttpStatus

class ForbiddenException(message: String) : CustomException(ErrorCode.FORBIDDEN, HttpStatus.FORBIDDEN, message) 