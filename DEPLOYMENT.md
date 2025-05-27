# DearGlobe EC2 배포 가이드

## 사전 준비사항

1. EC2 인스턴스 생성 및 Docker, Docker Compose 설치
2. 도메인 설정 (dearglobe.com이 EC2 인스턴스 IP를 가리키도록 설정)
3. EC2 보안 그룹에서 80, 443 포트 열기

## 배포 단계

### 1. 프로젝트 클론
```bash
git clone <your-repository-url>
cd dearglobe
```

### 2. 환경 변수 설정
```bash
# 환경 변수 파일이 없다면 예시 파일을 복사
cp env.example .env

# .env 파일을 편집하여 실제 값으로 변경
vi .env
```

**중요**: 프로덕션 환경에서는 반드시 강력한 비밀번호로 변경하세요!

**.env 파일에서 변경해야 할 주요 항목:**
- `MYSQL_ROOT_PASSWORD`: MySQL root 비밀번호
- `MYSQL_PASSWORD`: 애플리케이션 사용자 비밀번호
- `SPRING_DATASOURCE_PASSWORD`: Spring Boot 데이터베이스 비밀번호 (MYSQL_PASSWORD와 동일)

**환경 변수 설정 확인:**
```bash
# 환경 변수가 올바르게 설정되었는지 테스트
./scripts/test-env.sh
```

### 3. SSL 인증서 설정
`init-letsencrypt.sh` 파일에서 이메일 주소를 수정하세요:
```bash
email="your-email@example.com"
```

### 4. 도메인 변경 (필요시)
현재 설정된 도메인이 `dearglobe.com`입니다. 다른 도메인을 사용하려면:
- `data/nginx/default.conf`에서 `server_name` 수정
- `init-letsencrypt.sh`에서 `domains` 배열 수정

### 5. 애플리케이션 빌드 및 실행
```bash
# MySQL 먼저 실행 (헬스체크 대기)
docker-compose up -d mysql

# 백엔드 애플리케이션 실행 (MySQL 준비 완료 후 자동 시작)
docker-compose up -d app

# nginx와 certbot 실행
docker-compose up -d nginx certbot
```

### 6. SSL 인증서 발급
```bash
./init-letsencrypt.sh
```

### 7. 전체 서비스 재시작
```bash
docker-compose down
docker-compose up -d
```

## 서비스 관리

### 로그 확인
```bash
# 전체 로그
docker-compose logs -f

# 특정 서비스 로그
docker-compose logs -f app
docker-compose logs -f nginx
```

### 서비스 재시작
```bash
docker-compose restart app
docker-compose restart nginx
```

### 업데이트 배포
```bash
git pull
docker-compose build app
docker-compose up -d app
```

## 데이터베이스 관리

### MySQL 접속
```bash
# .env 파일에서 환경 변수 로드
source .env

# MySQL 컨테이너에 애플리케이션 사용자로 접속
docker-compose exec mysql mysql -u ${MYSQL_USER} -p${MYSQL_PASSWORD} ${MYSQL_DATABASE}

# 또는 root로 접속
docker-compose exec mysql mysql -u root -p${MYSQL_ROOT_PASSWORD}
```

### 데이터베이스 백업
```bash
# 백업 실행
./scripts/backup-mysql.sh

# 백업 파일 확인
ls -la backups/
```

### 데이터베이스 복원
```bash
# .env 파일에서 환경 변수 로드
source .env

# 백업 파일 복원
gunzip -c backups/${MYSQL_DATABASE}_backup_YYYYMMDD_HHMMSS.sql.gz | \
docker-compose exec -T mysql mysql -u root -p${MYSQL_ROOT_PASSWORD} ${MYSQL_DATABASE}
```

### 데이터베이스 모니터링
```bash
# MySQL 로그 확인
docker-compose logs mysql

# 슬로우 쿼리 로그 확인
docker-compose exec mysql tail -f /var/log/mysql/slow.log
```

## 주의사항

1. **보안**: 프로덕션 환경에서는 반드시 강력한 데이터베이스 비밀번호를 사용하세요.
2. **SSL 인증서**: 처음 SSL 인증서를 발급받을 때는 `init-letsencrypt.sh`의 `staging=1`로 설정하여 테스트해보세요.
3. **인증서 갱신**: 인증서는 자동으로 갱신되지만, 문제가 있을 경우 수동으로 갱신할 수 있습니다:
   ```bash
   docker-compose run --rm certbot renew
   ```
4. **데이터베이스 백업**: 정기적으로 데이터베이스 백업을 수행하세요.
5. **볼륨 관리**: MySQL 데이터는 Docker 볼륨에 저장되므로, 컨테이너를 삭제해도 데이터는 보존됩니다.
6. **포트 보안**: 프로덕션에서는 MySQL 포트(3306)를 외부에 노출하지 않는 것을 권장합니다. 