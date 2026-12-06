
# Stage 1: Build React frontend
FROM node:22 AS frontend-build

WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY index.html ./
COPY vite.config.js ./
COPY postcss.config.js ./
COPY tailwind.config.js ./
COPY public ./public
COPY src ./src

RUN npm run build


# Stage 2: Build Spring Boot backend
FROM maven:3.9-eclipse-temurin-17 AS backend-build

WORKDIR /app

COPY backend/pom.xml ./pom.xml
COPY backend/src ./src

# Copy React production files into Spring Boot
COPY --from=frontend-build /app/dist ./src/main/resources/static

RUN mvn clean package -DskipTests


# Stage 3: Run Spring Boot
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=backend-build /app/target/*.jar app.jar

EXPOSE 10000

ENTRYPOINT ["java", "-jar", "app.jar"]
