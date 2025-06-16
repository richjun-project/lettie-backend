-- letters 테이블에 letter_type과 image_url 컬럼 추가
ALTER TABLE letters 
ADD COLUMN letter_type ENUM('TEXT', 'IMAGE', 'PAIRING') NOT NULL DEFAULT 'TEXT' AFTER content;

ALTER TABLE letters 
ADD COLUMN image_url VARCHAR(500) NULL AFTER letter_type; 