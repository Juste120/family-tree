# =====================================
# Makefile - Family Tree (Gradle)
# =====================================

.PHONY: help build build-with-tests test test-coverage run run-prod clean \
        docker-build docker-run docker-stop docker-logs \
        docker-compose-up docker-compose-down docker-compose-logs

# =====================================
# Variables
# =====================================
APP_NAME=family-tree
JAR_PATH=build/libs
DOCKER_IMAGE=$(APP_NAME):latest
DOCKER_COMPOSE=docker-compose
GRADLE=./gradlew

# =====================================
# Aide
# =====================================
help: ## Afficher l'aide
	@echo "📌 Commandes disponibles :"
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | \
	awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-25s\033[0m %s\n", $$1, $$2}'

# =====================================
# Build & Tests (Gradle)
# =====================================
build: ## Compiler l'application (sans tests)
	@echo "🔨 Compilation (sans tests)..."
	$(GRADLE) clean bootJar -x test

build-with-tests: ## Compiler avec tests
	@echo "🔨 Compilation avec tests..."
	$(GRADLE) clean bootJar

test: ## Lancer les tests unitaires
	@echo "🧪 Exécution des tests..."
	$(GRADLE) test

test-coverage: ## Tests avec couverture (JaCoCo)
	@echo "🧪 Tests + coverage..."
	$(GRADLE) clean test jacocoTestReport
	@echo "📊 Rapport : build/reports/jacoco/test/html/index.html"

clean: ## Nettoyer le projet
	@echo "🧹 Nettoyage..."
	$(GRADLE) clean

# =====================================
# Run local
# =====================================
run: ## Lancer l'application en mode dev
	@echo "🚀 Démarrage en mode DEV..."
	$(GRADLE) bootRun --args='--spring.profiles.active=dev'

run-prod: ## Lancer le JAR en production
	@echo "🚀 Démarrage en mode PROD..."
	java -jar $(JAR_PATH)/*.jar --spring.profiles.active=prod

# =====================================
# Docker
# =====================================
docker-build: ## Build l'image Docker
	@echo "🐳 Build de l'image Docker..."
	docker build -t $(DOCKER_IMAGE) .

docker-run: ## Lancer le container Docker
	@echo "🐳 Lancement du container..."
	docker run -d -p 8080:8080 --name $(APP_NAME) $(DOCKER_IMAGE)

docker-stop: ## Arrêter et supprimer le container
	@echo "🛑 Arrêt du container..."
	docker stop $(APP_NAME) || true
	docker rm $(APP_NAME) || true

docker-logs: ## Logs du container Docker
	docker logs -f $(APP_NAME)

# =====================================
# Docker Compose (App + Neo4j)
# =====================================
docker-compose-up: ## Lancer l'environnement complet
	@echo "🐳🚀 Démarrage Docker Compose..."
	$(DOCKER_COMPOSE) up -d --build

docker-compose-down: ## Arrêter l'environnement
	@echo "🛑 Arrêt Docker Compose..."
	$(DOCKER_COMPOSE) down -v

docker-compose-logs: ## Logs Docker Compose
	$(DOCKER_COMPOSE) logs -f
