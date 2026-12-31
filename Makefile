.PHONY: help env up down ps logs be be-build audit

SHELL := /bin/bash
COMPOSE_FILE := deploy/docker-compose.dev.yml

help:
	@echo "LocketPay Dev Commands:"
	@echo "  make be        - Khoi dong PG16 + Redis7 + Mailpit va chay Backend (port 8080)"
	@echo "  make be-build  - Bien dich va dong goi backend-core (bo qua test)"
	@echo "  make up        - Chi bat Docker stack (PG16:5433, Redis:6379, Mailpit:8025)"
	@echo "  make down      - Tat Docker stack Dev (giu nguyen du lieu volume)"
	@echo "  make ps        - Xem trang thai cac container Dev"
	@echo "  make audit     - Chay audit_docs.py va pre_commit_secret_scan.sh"

env:
	@if [ ! -f .env ]; then \
		cp deploy/.env.example .env; \
		echo "[INFO] Da tao .env tu deploy/.env.example (chi dung cho local Dev)."; \
	fi

up: env
	docker compose -f $(COMPOSE_FILE) up -d --wait

down:
	docker compose -f $(COMPOSE_FILE) down

ps:
	docker compose -f $(COMPOSE_FILE) ps

logs:
	docker compose -f $(COMPOSE_FILE) logs -f

be-build:
	mvn -f backend-core/pom.xml install -DskipTests

be: up
	@echo "[INFO] Dang khoi dong LocketPay Backend (http://localhost:8080)..."
	@echo "[INFO] Mailpit UI: http://localhost:8025 | PG16: localhost:5433 | Redis7: localhost:6379"
	set -a; source .env; set +a; \
	mvn -f backend-core/pom.xml install -DskipTests && \
	mvn -f backend-core/pom.xml -pl locketpay-start spring-boot:run

audit:
	python3 .agents/skills/doc-framework-architect/scripts/audit_docs.py
	bash .agents/skills/implementation-reviewer/scripts/pre_commit_secret_scan.sh
