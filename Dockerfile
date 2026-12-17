# ====== BUILD ======
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app
# Les dépendances sont mises en cache tant que le pom ne change pas
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x ./mvnw && ./mvnw -q dependency:go-offline
COPY src src
RUN ./mvnw -q clean package -DskipTests

# ====== RUN ======
FROM eclipse-temurin:21-jre

WORKDIR /app
RUN useradd --system --uid 1001 --no-create-home app
COPY --from=build --chown=app:app /app/target/*.jar app.jar
USER app

ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
