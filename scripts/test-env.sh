#!/bin/bash
# 환경 변수 설정 테스트 스크립트

set -e

echo "=== 환경 변수 설정 테스트 ==="

# .env 파일 존재 확인
if [ ! -f .env ]; then
    echo "❌ .env 파일이 없습니다. env.example을 복사하여 .env 파일을 생성하세요."
    exit 1
fi

echo "✅ .env 파일이 존재합니다."

# .env 파일에서 환경 변수 로드
export $(cat .env | grep -v '#' | xargs)

# 필수 환경 변수 확인
required_vars=(
    "MYSQL_ROOT_PASSWORD"
    "MYSQL_DATABASE"
    "MYSQL_USER"
    "MYSQL_PASSWORD"
    "SPRING_DATASOURCE_URL"
    "SPRING_DATASOURCE_USERNAME"
    "SPRING_DATASOURCE_PASSWORD"
    "SPRING_JPA_HIBERNATE_DDL_AUTO"
    "SPRING_JPA_DATABASE_PLATFORM"
    "SPRING_PROFILES_ACTIVE"
)

echo ""
echo "=== 필수 환경 변수 확인 ==="

all_set=true
for var in "${required_vars[@]}"; do
    if [ -z "${!var}" ]; then
        echo "❌ $var 이 설정되지 않았습니다."
        all_set=false
    else
        echo "✅ $var = ${!var}"
    fi
done

echo ""
if [ "$all_set" = true ]; then
    echo "🎉 모든 필수 환경 변수가 설정되었습니다!"
    echo ""
    echo "=== Docker Compose 설정 검증 ==="
    docker-compose config --quiet && echo "✅ Docker Compose 설정이 유효합니다." || echo "❌ Docker Compose 설정에 오류가 있습니다."
else
    echo "❌ 일부 환경 변수가 누락되었습니다. .env 파일을 확인하세요."
    exit 1
fi 