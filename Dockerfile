# Image du service catalogue, construite à partir du jar produit par Maven.
# Image JRE minimale, utilisateur sans privilèges, aucun shell de build embarqué.
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S collector && adduser -S -G collector -u 10001 collector
WORKDIR /app
COPY target/catalogue-*.jar /app/service.jar
USER 10001
EXPOSE 8084
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/service.jar"]
