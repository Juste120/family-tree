# =========================
# Stage 1: Build
# =========================
FROM eclipse-temurin:17-jdk-alpine AS build

# Définir le répertoire de travail
WORKDIR /app

# Copier les fichiers Gradle (cache layer)
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./

# Rendre gradlew exécutable
RUN chmod +x gradlew

# Télécharger les dépendances (cache)
RUN ./gradlew dependencies --no-daemon

# Copier le code source
COPY src src

# Construire l'application (skip tests pour build rapide)
RUN ./gradlew clean bootJar -x test --no-daemon

# =========================
# Stage 2: Runtime
# =========================
FROM eclipse-temurin:17-jre-alpine

# Créer un utilisateur non-root
RUN addgroup -S spring && adduser -S spring -G spring

# Installer curl pour healthcheck
RUN apk add --no-cache curl

# Répertoire de travail
WORKDIR /app

# Copier le JAR depuis le stage de build
COPY --from=build /app/build/libs/*.jar app.jar

# Changer le propriétaire
RUN chown -R spring:spring /app

# Utilisateur non-root
USER spring:spring

# Exposer le port
EXPOSE 8080

# Variables d'environnement
ENV JAVA_OPTS="-Xms512m -Xmx1024m" \
    SPRING_PROFILE="prod"

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/api/v1/persons/health || exit 1

# Démarrage de l'application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -Dspring.profiles.active=$SPRING_PROFILE -jar app.jar"]