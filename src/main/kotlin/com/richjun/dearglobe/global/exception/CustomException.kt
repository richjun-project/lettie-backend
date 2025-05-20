package com.richjun.dearglobe.global.exception

import org.springframework.http.HttpStatus

abstract class CustomException(
    val errorCode: ErrorCode,
    val httpStatus: HttpStatus,
    override val message: String,
) : RuntimeException(message)

class UserNotFoundException(message: String = "사용자를 찾을 수 없습니다.") :
    CustomException(ErrorCode.USER_NOT_FOUND, HttpStatus.NOT_FOUND, message)

class DeletedUserException(message: String = "회원탈퇴한 사용자입니다.") :
    CustomException(ErrorCode.USER_NOT_FOUND, HttpStatus.NOT_FOUND, message)

class DuplicateEmailException(message: String = "이미 존재하는 이메일입니다.") :
    CustomException(ErrorCode.DUPLICATE_EMAIL, HttpStatus.CONFLICT, message)

class DuplicatePhoneNumberException(message: String = "이미 존재하는 전화번호입니다.") :
    CustomException(ErrorCode.DUPLICATE_PHONE_NUMBER, HttpStatus.CONFLICT, message)

class InvalidCredentialsException(message: String = "잘못된 이메일 또는 비밀번호입니다.") :
    CustomException(ErrorCode.INVALID_CREDENTIALS, HttpStatus.UNAUTHORIZED, message)

class InvalidTokenException(message: String = "유효하지 않은 토큰입니다.") :
    CustomException(ErrorCode.INVALID_TOKEN, HttpStatus.UNAUTHORIZED, message)

class TokenExpiredException(message: String = "만료된 토큰입니다.") :
    CustomException(ErrorCode.TOKEN_EXPIRED, HttpStatus.UNAUTHORIZED, message) 