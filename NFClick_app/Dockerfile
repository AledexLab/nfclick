ARG JAVA_VERSION=27
FROM eclipse-temurin:${JAVA_VERSION}-jdk AS build
WORKDIR /src
ARG MAVEN_PROFILE=
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw
COPY src src
RUN if [ -n "$MAVEN_PROFILE" ]; then ./mvnw -q -B -P"$MAVEN_PROFILE" -DskipTests package; else ./mvnw -q -B -DskipTests package; fi

FROM eclipse-temurin:${JAVA_VERSION}-jre
WORKDIR /app
COPY --from=build /src/target/NFClick_app-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080 8081 9090
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
