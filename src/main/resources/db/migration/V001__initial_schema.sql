-- 사용자 테이블
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(255) NOT NULL,
    country_code VARCHAR(255) NOT NULL,
    phone_number VARCHAR(255) NOT NULL,
    refresh_token VARCHAR(255),
    fcm_token VARCHAR(255),
    gender ENUM('MALE', 'FEMALE'),
    age INT,
    is_profile_created BOOLEAN NOT NULL DEFAULT FALSE,
    is_notification_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    occupation VARCHAR(255),
    bio TEXT,
    profile_image_url VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_user_email (email),
    INDEX idx_user_refresh_token (refresh_token),
    INDEX idx_user_deleted (is_deleted)
);

-- 사용자 관심사 테이블
CREATE TABLE user_interests (
    user_id BIGINT NOT NULL,
    interest VARCHAR(255) NOT NULL,
    PRIMARY KEY (user_id, interest),
    CONSTRAINT fk_user_interests_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 사용자 성격 테이블
CREATE TABLE user_characters (
    user_id BIGINT NOT NULL,
    characters VARCHAR(255) NOT NULL,
    PRIMARY KEY (user_id, characters),
    CONSTRAINT fk_user_characters_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 연락처 정보 테이블
CREATE TABLE contact_info (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    email VARCHAR(255),
    messenger VARCHAR(255),
    message VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_contact_info_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 대화 테이블
CREATE TABLE conversations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    partner_id BIGINT NOT NULL,
    exchange_count INT NOT NULL DEFAULT 0,
    contact_exchange_status ENUM('NOT_ELIGIBLE', 'ELIGIBLE', 'REQUESTED', 'ACCEPTED', 'REJECTED') NOT NULL DEFAULT 'NOT_ELIGIBLE',
    user_contact_shared BOOLEAN DEFAULT FALSE,
    partner_contact_shared BOOLEAN DEFAULT FALSE,
    requester_id BIGINT,
    is_blocked BOOLEAN DEFAULT FALSE,
    blocked_by BIGINT,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_conversation_user_id (user_id),
    INDEX idx_conversation_partner_id (partner_id),
    INDEX idx_conversation_user_partner (user_id, partner_id),
    INDEX idx_conversation_updated_at (updated_at),
    CONSTRAINT fk_conversation_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_conversation_partner FOREIGN KEY (partner_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 편지 테이블
CREATE TABLE letters (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    letter_type ENUM('TEXT', 'IMAGE', 'PAIRING') NOT NULL DEFAULT 'TEXT',
    image_url VARCHAR(500),
    user_id BIGINT NOT NULL,
    conversation_id BIGINT,
    exchange_count INT NOT NULL DEFAULT 0,
    is_public BOOLEAN DEFAULT TRUE,
    is_reply BOOLEAN DEFAULT FALSE,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_letter_user_id (user_id),
    INDEX idx_letter_conversation_id (conversation_id),
    INDEX idx_letter_public_created (is_public, created_at),
    INDEX idx_letter_deleted (is_deleted),
    CONSTRAINT fk_letter_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_letter_conversation FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE SET NULL
);

-- 편지 태그 테이블
CREATE TABLE letter_tags (
    letter_id BIGINT NOT NULL,
    tag VARCHAR(255) NOT NULL,
    PRIMARY KEY (letter_id, tag),
    CONSTRAINT fk_letter_tags_letter FOREIGN KEY (letter_id) REFERENCES letters(id) ON DELETE CASCADE
);

-- 편지 열람 기록 테이블
CREATE TABLE letter_open_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    letter_id BIGINT NOT NULL,
    opened_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY unique_user_letter (user_id, letter_id),
    INDEX idx_letter_open_letter_id (letter_id),
    CONSTRAINT fk_letter_open_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_letter_open_letter FOREIGN KEY (letter_id) REFERENCES letters(id) ON DELETE CASCADE
);

-- 알림 테이블
CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    content VARCHAR(255) NOT NULL,
    type ENUM('NEW_LETTER', 'CONTACT_EXCHANGE_REQUEST', 'CONTACT_EXCHANGE_APPROVED', 'CONTACT_EXCHANGE_REJECTED', 'EXCHANGE_ELIGIBLE', 'CONVERSATION_DELETED', 'LETTER_OPENED', 'SYSTEM_NOTICE') NOT NULL,
    reference_id BIGINT,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_notification_user_read (user_id, is_read),
    INDEX idx_notification_user_created (user_id, created_at),
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 차단 사용자 테이블
CREATE TABLE blocked_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    blocked_user_id BIGINT NOT NULL,
    reason_type ENUM('SPAM', 'INAPPROPRIATE_CONTENT', 'HARASSMENT', 'FAKE_PROFILE', 'OTHER'),
    reason VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_blocked_user_blocked (user_id, blocked_user_id),
    CONSTRAINT fk_blocked_user_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_blocked_user_blocked FOREIGN KEY (blocked_user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 신고 테이블
CREATE TABLE reports (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL,
    reported_user_id BIGINT NOT NULL,
    reason_type ENUM('SPAM', 'INAPPROPRIATE_CONTENT', 'HARASSMENT', 'FAKE_PROFILE', 'OTHER') NOT NULL,
    detail_reason VARCHAR(255) NOT NULL,
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED', 'REVIEWING') NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_report_reported_user_id (reported_user_id),
    INDEX idx_report_status (status),
    CONSTRAINT fk_report_reporter FOREIGN KEY (reporter_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_report_reported FOREIGN KEY (reported_user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 공지사항 테이블
CREATE TABLE notices (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    category ENUM('ANNOUNCEMENT', 'MAINTENANCE', 'UPDATE', 'EVENT') NOT NULL DEFAULT 'ANNOUNCEMENT',
    is_important BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_notice_active_important_created (is_active, is_important, created_at)
);

-- FAQ 테이블
CREATE TABLE support_faqs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    question VARCHAR(255) NOT NULL,
    answer TEXT NOT NULL,
    category ENUM('GENERAL', 'ACCOUNT', 'TECHNICAL', 'BILLING', 'OTHER') NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_faq_active_order (is_active, display_order)
);

-- 앱 버전 테이블
CREATE TABLE app_versions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    version VARCHAR(255) NOT NULL,
    build_number INT NOT NULL,
    platform ENUM('ANDROID', 'IOS') NOT NULL,
    release_notes TEXT NOT NULL,
    is_force_update BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    download_url VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_app_version_platform_active (platform, is_active)
);

-- 문의 테이블
CREATE TABLE inquiries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    category ENUM('GENERAL', 'TECHNICAL', 'BUG', 'FEATURE', 'OTHER') NOT NULL,
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    answer TEXT,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_inquiry_user_deleted (user_id, is_deleted),
    INDEX idx_inquiry_status_deleted (status, is_deleted),
    CONSTRAINT fk_inquiry_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 젬 거래 테이블
CREATE TABLE gem_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    amount INT NOT NULL,
    type ENUM('PURCHASE', 'USAGE', 'REWARD', 'REFUND') NOT NULL,
    payment_id VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_gem_transaction_user_created (user_id, created_at),
    CONSTRAINT fk_gem_transaction_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 젬 패키지 테이블
CREATE TABLE gem_packages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    amount INT NOT NULL,
    price INT NOT NULL,
    bonus_percentage INT NOT NULL DEFAULT 0,
    is_popular BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    INDEX idx_gem_package_active_popular (is_active, is_popular)
);

-- 편지 열람 통계 테이블
CREATE TABLE letter_opening_stats (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    free_opens_used_today INT NOT NULL DEFAULT 0,
    ad_watched_today BOOLEAN NOT NULL DEFAULT FALSE,
    date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_letter_opening_user_date (user_id, date),
    CONSTRAINT fk_letter_opening_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
); 