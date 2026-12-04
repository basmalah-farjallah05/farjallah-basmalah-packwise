# ★ NOTION D1 — Docker : image multi-étapes du backend
#   Étape 1 compile avec Maven, étape 2 ne garde que le .jar dans une petite image Java : image légère.
# ---------- Étape 1 : compilation avec Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# Téléchargement des dépendances dans une couche séparée (cache Docker)
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

# ---------- Étape 2 : exécution avec un JRE léger ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S packwise && adduser -S packwise -G packwise
COPY --from=build /app/target/packwise-api.jar app.jar
USER packwise
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --start-period=40s --retries=10 \
  CMD wget -qO- http://localhost:8080/actuator/health | grep -q UP || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
