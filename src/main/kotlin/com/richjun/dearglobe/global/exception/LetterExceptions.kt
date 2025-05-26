package com.richjun.dearglobe.global.exception

import org.springframework.http.HttpStatus

class LetterAlreadyRepliedException(message: String = "이미 대화를 시작한 편지입니다.") :
    CustomException(ErrorCode.LETTER_ALREADY_REPLIED, HttpStatus.FORBIDDEN, message)

class LetterSelfReplyNotAllowedException(message: String = "자신의 편지에는 답장할 수 없습니다.") :
    CustomException(ErrorCode.LETTER_SELF_REPLY_NOT_ALLOWED, HttpStatus.FORBIDDEN, message)

class LetterPrivateAccessDeniedException(message: String = "비공개 편지입니다.") :
    CustomException(ErrorCode.LETTER_PRIVATE_ACCESS_DENIED, HttpStatus.FORBIDDEN, message)

class LetterConcurrentReplyException(message: String = "다른 사용자가 이미 이 편지에 답장을 시작했습니다.") :
    CustomException(ErrorCode.LETTER_CONCURRENT_REPLY, HttpStatus.CONFLICT, message) 