# --- build stage ---
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# copy only pom first (speeds up dependency caching)
COPY pom.xml ./

# download dependencies (no wrapper needed since image has maven)
RUN mvn -B -ntp dependency:go-offline

# copy sources and build
COPY src ./src
RUN mvn -B -ntp package -DskipTests

# --- runtime stage ---
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

ENV JAVA_OPTS="-Xms256m -Xmx512m"
EXPOSE 8080
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
