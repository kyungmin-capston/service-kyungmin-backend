# jar는 CI(또는 로컬)에서 먼저 빌드한다: ./gradlew bootJar -x test
#
# Spring Boot layered jar를 레이어별로 풀어서 COPY한다.
# 라이브러리(dependencies)는 거의 안 바뀌므로 Docker 레이어가 그대로 재사용되고,
# 배포 때마다 서버가 새로 받는 건 우리 코드(application) 레이어 몇 MB뿐이다.
FROM eclipse-temurin:21-jre-alpine AS extract
WORKDIR /build
COPY build/libs/app.jar app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S app && adduser -S app -G app
USER app

# 자주 안 바뀌는 순서대로 쌓는다 (앞 레이어가 같으면 캐시 재사용)
COPY --from=extract /build/extracted/dependencies/ ./
COPY --from=extract /build/extracted/spring-boot-loader/ ./
COPY --from=extract /build/extracted/snapshot-dependencies/ ./
COPY --from=extract /build/extracted/application/ ./

# 기본 힙 제한. 서버별로는 BACKEND_ENV의 JAVA_TOOL_OPTIONS로 덮어쓴다.
ENV JAVA_TOOL_OPTIONS="-Xms128m -Xmx384m -XX:MaxMetaspaceSize=192m -XX:+UseSerialGC"

EXPOSE 8080
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
