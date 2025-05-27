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
Spring Boot 애플리케이션의 환경 변수를 설정하세요. (데이터베이스 연결 정보 등)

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
# 백엔드 애플리케이션만 먼저 실행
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

## 주의사항

1. 처음 SSL 인증서를 발급받을 때는 `init-letsencrypt.sh`의 `staging=1`로 설정하여 테스트해보세요.
2. 인증서는 자동으로 갱신되지만, 문제가 있을 경우 수동으로 갱신할 수 있습니다:
   ```bash
   docker-compose run --rm certbot renew
   ```
3. 데이터베이스 연결 정보는 환경 변수나 별도 설정 파일로 관리하세요. 