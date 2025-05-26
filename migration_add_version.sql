-- Letter 테이블에 version 컬럼 추가 (동시성 제어용)
ALTER TABLE letters ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- 기존 데이터의 version을 0으로 초기화 (이미 DEFAULT로 설정되어 있음)
UPDATE letters SET version = 0 WHERE version IS NULL; 