# Sofka
# Bank Microservices
Date: 2025-08-29

Two Spring Boot 3.x microservices:
- **identity-service** (Persona, Cliente)
- **accounts-service** (Cuenta, Movimiento, Reporte + Outbox → Kafka)

## Run infra
```bash
docker compose up -d
```
- PG identity: localhost:5433 (identity_db / identity_user / identity_pass)
- PG accounts: localhost:5434 (accounts_db / accounts_user / accounts_pass)
- Kafka UI: http://localhost:8085

## Build & run services
```bash
cd microservices/identity-service && ./mvnw spring-boot:run
# in another terminal
cd microservices/accounts-service && ./mvnw spring-boot:run
```

## Docker build (optional)
```bash
cd microservices/identity-service && docker build -t identity-service:local .
cd microservices/accounts-service && docker build -t accounts-service:local .
```

## Postman
Use the provided collection: `postman_collection.json`

