FROM openjdk:17-jdk-slim

WORKDIR /app

# 미리 빌드된 JAR 파일 복사
COPY build/libs/*.jar app.jar

# .env 파일 복사
COPY .env .

# 포트 노출
EXPOSE 8080

# 애플리케이션 실행
ENTRYPOINT ["java", "-jar", "app.jar"] 