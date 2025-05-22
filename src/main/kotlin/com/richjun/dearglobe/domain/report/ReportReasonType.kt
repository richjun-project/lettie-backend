package com.richjun.dearglobe.domain.report

/**
 * 신고 사유 유형
 */
enum class ReportReasonType {
    INAPPROPRIATE_CONTENT,    // 부적절한 내용
    HARASSMENT,              // 괴롭힘
    SPAM,                    // 스팸
    SCAM,                    // 사기
    HATE_SPEECH,             // 혐오 발언
    PERSONAL_INFO,           // 개인정보 유출
    OTHER                    // 기타
} 