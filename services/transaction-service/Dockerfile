# Build the jar first: ./gradlew :services:transaction-service:bootJar
# (Alternatively: ./gradlew :services:transaction-service:bootBuildImage for a buildpack image.)
FROM eclipse-temurin:25-jre AS extract
WORKDIR /app
COPY build/libs/transaction-service.jar app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --uid 10001 app
USER 10001
COPY --from=extract /app/extracted/dependencies/ ./
COPY --from=extract /app/extracted/spring-boot-loader/ ./
COPY --from=extract /app/extracted/snapshot-dependencies/ ./
COPY --from=extract /app/extracted/application/ ./
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "org.springframework.boot.loader.launch.JarLauncher"]
