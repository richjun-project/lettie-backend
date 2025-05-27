#!/bin/bash
# MySQL이 준비될 때까지 대기하는 스크립트

set -e

# .env 파일에서 환경 변수 로드
if [ -f .env ]; then
    export $(cat .env | grep -v '#' | xargs)
fi

host="$1"
shift
cmd="$@"

until mysql -h"$host" -u"$SPRING_DATASOURCE_USERNAME" -p"$SPRING_DATASOURCE_PASSWORD" -e 'SELECT 1'; do
  >&2 echo "MySQL is unavailable - sleeping"
  sleep 1
done

>&2 echo "MySQL is up - executing command"
exec $cmd 