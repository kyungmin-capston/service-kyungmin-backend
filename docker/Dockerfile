# jar는 CI(또는 로컬)에서 먼저 빌드한다: ./gradlew bootJar -x test
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S app && adduser -S app -G app
USER app

COPY build/libs/app.jar app.jar

# t3.micro(1GB) 한 대에서 blue/green 전환 시 JVM 두 개가 잠깐 동시에 뜨므로 힙을 제한한다.
# 필요하면 호스트의 .env에서 JAVA_TOOL_OPTIONS로 덮어쓸 수 있다.
ENV JAVA_TOOL_OPTIONS="-Xms128m -Xmx384m -XX:MaxMetaspaceSize=192m -XX:+UseSerialGC"

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
