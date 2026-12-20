
# ==========================================
# FASE 1: COMPILAR LA APLICACIÓN
# ==========================================
FROM maven:3.9.9-eclipse-temurin-25 AS build

WORKDIR /app

# Copiar el proyecto
COPY . .

# Compilar y generar el archivo JAR
RUN mvn clean package -DskipTests


# ==========================================
# FASE 2: EJECUTAR LA APLICACIÓN
# ==========================================
FROM eclipse-temurin:25-jre

WORKDIR /app

# Copiar el JAR generado
COPY --from=build /app/target/*.jar app.jar

# Puerto de Render
EXPOSE 10000

# Iniciar Spring Boot
ENTRYPOINT ["java", "-jar", "app.jar"]
