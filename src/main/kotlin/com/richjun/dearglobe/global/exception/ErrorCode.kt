package com.richjun.dearglobe.global.exception

enum class ErrorCode(
    val code: String,
    val message: String
) {
    // 인증 관련 에러
    INVALID_TOKEN("AUTH_001", "유효하지 않은 토큰입니다."),
    TOKEN_EXPIRED("AUTH_002", "만료된 토큰입니다."),
    INVALID_CREDENTIALS("AUTH_003", "잘못된 이메일 또는 비밀번호입니다."),
    FORBIDDEN("AUTH_004", "접근 권한이 없습니다."),
    INVALID_PASSWORD("AUTH_005", "비밀번호가 일치하지 않습니다."),

    // 사용자 관련 에러
    USER_NOT_FOUND("USER_001", "사용자를 찾을 수 없습니다."),
    DUPLICATE_EMAIL("USER_002", "이미 존재하는 이메일입니다."),
    DUPLICATE_PHONE_NUMBER("USER_003", "이미 존재하는 전화번호입니다."),

    // 편지 관련 에러
    LETTER_NOT_FOUND("LETTER_001", "편지를 찾을 수 없습니다."),
    LETTER_ALREADY_REPLIED("LETTER_002", "이미 대화를 시작한 편지입니다."),
    LETTER_SELF_REPLY_NOT_ALLOWED("LETTER_003", "자신의 편지에는 답장할 수 없습니다."),
    LETTER_PRIVATE_ACCESS_DENIED("LETTER_004", "비공개 편지입니다."),
    LETTER_CONCURRENT_REPLY("LETTER_005", "다른 사용자가 이미 이 편지에 답장을 시작했습니다."),

    // 신고 관련 에러
    REPORT_NOT_FOUND("REPORT_001", "신고 내역을 찾을 수 없습니다."),
    DUPLICATE_REPORT("REPORT_002", "이미 신고한 대상입니다."),

    // 일반 리소스 관련 에러
    RESOURCE_NOT_FOUND("RESOURCE_001", "리소스를 찾을 수 없습니다."),
    INVALID_REQUEST("RESOURCE_002", "잘못된 요청입니다."),

    // 서버 에러
    INTERNAL_SERVER_ERROR("SERVER_001", "서버 내부 에러가 발생했습니다."),

    // 유효성 검사 에러
    INVALID_INPUT_VALUE("COMMON_001", "잘못된 입력값입니다."),
    METHOD_NOT_ALLOWED("COMMON_002", "지원하지 않는 HTTP 메서드입니다."),
    INVALID_TYPE_VALUE("COMMON_003", "잘못된 타입의 값입니다."),
    MISSING_REQUEST_PARAMETER("COMMON_004", "필수 파라미터가 누락되었습니다."),

    // 차단 관련 에러
    DUPLICATE_BLOCK("B001", "이미 차단한 사용자입니다.")
} 