# Stage 1: Build React and Spring Boot
FROM eclipse-temurin:25-jdk AS build

WORKDIR /app

COPY --from=node:24 /usr/local/bin/node /usr/local/bin/node
COPY --from=node:24 /usr/local/lib/node_modules /usr/local/lib/node_modules

RUN ln -s /usr/local/lib/node_modules/npm/bin/npm-cli.js /usr/local/bin/npm

COPY . .

RUN chmod +x mvnw

RUN ./mvnw clean package -Pproduction -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/target/BloggingProject-0.0.1-SNAPSHOT.jar app.jar

RUN useradd --system --uid 10001 skillroute

USER 10001

ENV SPRING_PROFILES_ACTIVE=prod

EXPOSE 8080

ENTRYPOINT ["java", "-Xmx256m", "-jar", "app.jar"]