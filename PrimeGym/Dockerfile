# Etapa 1: Compilacion con Maven y Java 21
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Descarga de dependencias en cache antes de copiar el codigo fuente
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Compilacion del JAR ejecutable de Spring Boot (incluye Thymeleaf, CSS, JS e imagenes)
COPY src ./src
RUN mvn -B -DskipTests clean package

# Etapa 2: Ejecucion liviana con Java 21 JRE (sin Maven ni archivos de desarrollo)
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/primegym-*.jar app.jar

ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65.0"

EXPOSE 8102

CMD ["java", "-jar", "app.jar"]
