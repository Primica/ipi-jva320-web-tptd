# Outils fournis par le flake Nix (direnv / nix develop) — pas de fallback système.
MVN      ?= mvn
COMPOSE  ?= podman-compose
APP_PID  := .podman/app.pid
APP_LOG  := .podman/app.log

.PHONY: help setup setup-deps setup-db run stop test clean check-tools

help:
	@echo "Cibles :"
	@echo "  make setup     Dépendances Maven + PostgreSQL (Podman)"
	@echo "  make run       Lance l'app en arrière-plan"
	@echo "  make test      Lance les tests (unit + intégration + e2e)"
	@echo "  make stop      Arrête l'app + containers PostgreSQL"
	@echo "  make clean     Nettoie le build Maven"

check-tools:
	@command -v mvn >/dev/null || { echo "mvn introuvable — direnv allow / nix develop"; exit 1; }
	@command -v podman >/dev/null || { echo "podman introuvable — direnv allow / nix develop"; exit 1; }
	@command -v podman-compose >/dev/null || { echo "podman-compose introuvable — entre dans le flake"; exit 1; }
	@command -v pg_isready >/dev/null || { echo "pg_isready introuvable — entre dans le flake"; exit 1; }

setup: check-tools setup-deps setup-db
	@echo ""
	@echo "Setup terminé → make run  (http://localhost:8080/)"

setup-deps:
	@echo "==> Dépendances Maven"
	$(MVN) -DskipTests dependency:resolve
	$(MVN) -DskipTests compile

setup-db:
	@echo "==> PostgreSQL via Podman (local au projet, .podman/)"
	@test -n "$$CONTAINERS_STORAGE_CONF" || { echo "Env Podman projet absent — direnv allow / nix develop"; exit 1; }
	$(COMPOSE) -f compose.yml up -d
	@echo "Attente de PostgreSQL…"
	@i=0; \
	until pg_isready -h localhost -p 5432 -U ipi -d ipi_jva320_web >/dev/null 2>&1; do \
		i=$$((i+1)); \
		if [ $$i -gt 60 ]; then echo "Timeout PostgreSQL"; exit 1; fi; \
		sleep 1; \
	done
	@echo "Création de la base de test si besoin…"
	@PGPASSWORD=ipi psql -h localhost -U ipi -d postgres -v ON_ERROR_STOP=1 -tc \
		"SELECT 1 FROM pg_database WHERE datname='ipi_jva320_web_test'" | grep -q 1 \
		|| PGPASSWORD=ipi psql -h localhost -U ipi -d postgres -c \
		"CREATE DATABASE ipi_jva320_web_test OWNER ipi;"
	@echo "PostgreSQL prêt (dev: ipi_jva320_web, test: ipi_jva320_web_test)"

run: check-tools
	@mkdir -p .podman
	@if [ -f $(APP_PID) ] && kill -0 $$(cat $(APP_PID)) 2>/dev/null; then \
		echo "App déjà en cours (PID $$(cat $(APP_PID))) — make stop d'abord"; exit 1; \
	fi
	@echo "==> Spring Boot → http://localhost:8080/"
	@nohup $(MVN) spring-boot:run > $(APP_LOG) 2>&1 & echo $$! > $(APP_PID)
	@echo "Démarré (PID $$(cat $(APP_PID))) — logs: $(APP_LOG) — arrêt: make stop"

stop: check-tools
	@echo "==> Arrêt de l'application"
	@if [ -f $(APP_PID) ]; then \
		pid=$$(cat $(APP_PID)); \
		if kill -0 $$pid 2>/dev/null; then \
			pkill -P $$pid 2>/dev/null || true; \
			kill $$pid 2>/dev/null || true; \
			sleep 1; \
			kill -9 $$pid 2>/dev/null || true; \
			pkill -9 -P $$pid 2>/dev/null || true; \
			echo "App arrêtée (PID $$pid)"; \
		else \
			echo "PID $$pid déjà mort"; \
		fi; \
		rm -f $(APP_PID); \
	else \
		echo "Pas de PID file"; \
	fi
	@# Motifs avec [x] pour ne pas matcher la propre ligne de commande make/pkill
	@-pkill -f 'com\.ipi\.jva320\.J[v]a320Application' >/dev/null 2>&1 || true
	@-pkill -f '[s]pring-boot:run' >/dev/null 2>&1 || true
	@echo "==> Arrêt des containers Podman"
	@$(COMPOSE) -f compose.yml down --remove-orphans
	@-podman stop jva320-postgres >/dev/null 2>&1 || true
	@-podman rm -f jva320-postgres >/dev/null 2>&1 || true
	@echo "Stop terminé."

test: check-tools setup-db
	@echo "==> Tests unitaires / intégration / e2e"
	$(MVN) test

clean: check-tools
	$(MVN) clean
