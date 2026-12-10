# syntax=docker/dockerfile:1

# ============================================================
# Etapa 1: compilación del jar ejecutable con Maven
# ============================================================
FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /app

# Se copian primero el descriptor y el código fuente
COPY pom.xml .
COPY src ./src

# Se genera el jar sin ejecutar la suite de pruebas
RUN mvn -B clean package -DskipTests

# ============================================================
# Etapa 2: imagen liviana de ejecución (JRE 17)
# ============================================================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Usuario sin privilegios para ejecutar la aplicación
RUN addgroup -S app && adduser -S app -G app

COPY --from=build /app/target/*.jar app.jar

# Render inyecta la variable PORT. El plan gratuito dispone de 512 MB de RAM.
# Spring Boot 4 + Springdoc + Hibernate necesitan más de 96 MB de metaspace
# (se detectó OutOfMemoryError: Metaspace en pruebas de carga reales).
ENV JAVA_OPTS="-Xmx256m -XX:MaxMetaspaceSize=192m -XX:ReservedCodeCacheSize=48m -XX:+UseSerialGC"

USER app
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
