# syntax=docker/dockerfile:1

# Etapa 1: compilar con JDK 21 (el proyecto declara Java 21).
FROM eclipse-temurin:21-jdk AS compilacion
WORKDIR /codigo
COPY . .
RUN chmod +x mvnw && ./mvnw -B -ntp -DskipTests package

# Etapa 2: imagen final liviana, solo el JRE y el jar.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=compilacion /codigo/target/*.jar app.jar

# En contenedor todos escuchan en 8080; el puerto externo lo decide compose/ALB.
ENV SERVER_PORT=8080
EXPOSE 8080

ENTRYPOINT ["java","-XX:MaxRAMPercentage=75","-jar","/app/app.jar"]