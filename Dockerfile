# Imagen reproducible del MVP (hallazgo SEC-08). Build multi-stage: compila con Maven y corre
# sobre una imagen JRE liviana. La configuracion de ejecucion llega por el perfil 'docker'
# (application-docker.properties) y las credenciales por variables de entorno.

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=docker
ENTRYPOINT ["java", "-jar", "app.jar"]
