# Imagen de la API de MAKUCHI: compila con Maven y ejecuta con un JRE liviano
FROM maven:3.9-eclipse-temurin-21 AS compilacion
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system makuchi
COPY --from=compilacion /app/target/makuchi-api-*.jar app.jar
USER makuchi
# El plan gratuito tiene 512 MB de memoria: se limita la memoria de la JVM
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -Xss512k"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
