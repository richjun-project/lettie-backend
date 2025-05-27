#!/bin/bash
# MySQL 데이터베이스 백업 스크립트

set -e

# .env 파일에서 환경 변수 로드
if [ -f .env ]; then
    export $(cat .env | grep -v '#' | xargs)
fi

# 설정
BACKUP_DIR="./backups"
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="${MYSQL_DATABASE}_backup_${DATE}.sql"

# 백업 디렉토리 생성
mkdir -p $BACKUP_DIR

echo "Starting MySQL backup for database: ${MYSQL_DATABASE}..."

# Docker Compose를 통해 mysqldump 실행
docker-compose exec -T mysql mysqldump \
  -u root \
  -p${MYSQL_ROOT_PASSWORD} \
  --single-transaction \
  --routines \
  --triggers \
  ${MYSQL_DATABASE} > "${BACKUP_DIR}/${BACKUP_FILE}"

# 압축
gzip "${BACKUP_DIR}/${BACKUP_FILE}"

echo "Backup completed: ${BACKUP_DIR}/${BACKUP_FILE}.gz"

# 7일 이상 된 백업 파일 삭제
find $BACKUP_DIR -name "*.gz" -mtime +7 -delete

echo "Old backups cleaned up" 