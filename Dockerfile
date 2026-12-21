FROM eclipse-temurin:21-jdk-jammy AS build

WORKDIR /workspace

COPY Recommendation_System/mvnw ./mvnw
COPY Recommendation_System/.mvn ./.mvn
COPY Recommendation_System/pom.xml ./pom.xml
RUN chmod +x ./mvnw

RUN ./mvnw -B -DskipTests dependency:go-offline

COPY Recommendation_System/src ./src
RUN ./mvnw -B -DskipTests package \
    && jar_path="$(find target -maxdepth 1 -type f -name '*.jar' ! -name '*.original' -print -quit)" \
    && test -n "$jar_path" \
    && mkdir -p /app \
    && cp "$jar_path" /app/app.jar

FROM eclipse-temurin:21-jre-jammy AS runtime

WORKDIR /app
RUN groupadd --system nebula && useradd --system --gid nebula --home-dir /app nebula
COPY --from=build --chown=nebula:nebula /app/app.jar ./app.jar

USER nebula
EXPOSE 10000
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
