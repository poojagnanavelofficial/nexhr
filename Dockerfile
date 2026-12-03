FROM node:22-alpine AS ui
WORKDIR /web
COPY frontend/ ./
RUN npm install && npm run build
FROM maven:3.9.9-eclipse-temurin-17 AS api
WORKDIR /service
COPY backend/pom.xml ./
COPY backend/src ./src
COPY --from=ui /web/dist ./src/main/resources/static
RUN mvn -B package -DskipTests
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=api /service/target/nexhr-api-0.1.0-SNAPSHOT.jar app.jar
USER 10001
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=58 -XX:+UseSerialGC -Xss512k"
ENTRYPOINT ["java","-jar","app.jar"]
