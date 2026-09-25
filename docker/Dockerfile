# ---- build ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# 의존성 레이어를 먼저 캐시해서 소스만 바뀐 빌드는 빠르게
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon > /dev/null

COPY src ./src
# 테스트는 로컬 Postgres가 필요해서 이미지 빌드에서는 제외
RUN ./gradlew bootJar -x test --no-daemon \
 && cp "$(ls build/libs/*.jar | grep -v plain)" app.jar

# ---- runtime ----
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S app && adduser -S app -G app
USER app

COPY --from=build /workspace/app.jar app.jar

# t3.micro(1GB) 한 대에서 blue/green 전환 시 JVM 두 개가 잠깐 동시에 뜨므로 힙을 제한한다.
# 필요하면 호스트의 .env에서 JAVA_TOOL_OPTIONS로 덮어쓸 수 있다.
ENV JAVA_TOOL_OPTIONS="-Xms128m -Xmx384m -XX:MaxMetaspaceSize=192m -XX:+UseSerialGC"

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
