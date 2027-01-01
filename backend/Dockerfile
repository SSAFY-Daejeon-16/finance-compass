FROM eclipse-temurin:25-jdk AS build
WORKDIR /src
COPY . .
RUN sh ./gradlew :fc-api:bootJar --no-daemon

FROM eclipse-temurin:25-jre
# 모든 컨테이너의 시간대는 Asia/Seoul (아키텍처 설계서 10장)
ENV JAVA_TOOL_OPTIONS="-Duser.timezone=Asia/Seoul"
COPY --from=build /src/fc-api/build/libs/fc-api-*.jar /app/fc-api.jar
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/fc-api.jar"]
