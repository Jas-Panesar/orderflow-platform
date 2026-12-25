# OrderFlow — Event-Driven Order Fulfillment

OrderFlow is a locally runnable microservices project built with Java 21 and Spring Boot. An order moves asynchronously through inventory reservation and a recorded notification outcome.

## Services

| Service | Responsibility | Local URL |
| --- | --- | --- |
| Order Service | Accepts orders, exposes order status, and publishes `OrderCreated` from a PostgreSQL outbox | `http://localhost:8081` |
| Inventory Service | Reserves stock, deduplicates consumed order events, and publishes reservation outcomes from its outbox | `http://localhost:8082` |
| Notification Service | Consumes reservation outcomes and stores a notification record | `http://localhost:8083` |
| Redpanda | Kafka-compatible event broker | `localhost:19092` |

Each service owns a separate PostgreSQL database. Flyway creates the schema and seeds three inventory SKUs at startup.

## Run locally

Requirements: Docker Desktop with Compose and enough memory for Redpanda plus the three application containers.

```powershell
cd projects/orderflow-platform
docker compose up --build
```

Place an order using a seeded SKU:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/orders `
  -ContentType 'application/json' -Body '{"sku":"COFFEE-MUG","quantity":2}'
```

The response initially has `PROCESSING` status. Poll its `id` at `GET /api/orders/{id}` until it becomes `CONFIRMED` or `REJECTED`. Inspect recorded outcomes at `GET http://localhost:8083/api/notifications`.

Try a rejection with `MONITOR-27` and quantity `4` (only three are seeded). A nonexistent SKU also produces a rejected order. Seed stock is in `services/inventory-service/src/main/resources/db/migration/V1__create_inventory.sql`.

Health endpoints are available at `/actuator/health` on each service. Stop the stack with `docker compose down`; add `-v` if you also want to delete the local PostgreSQL data.

## Event flow

```text
POST /api/orders
  -> Order Service saves order + outbox row in one DB transaction
  -> outbox publisher sends orders.created
  -> Inventory Service locks and updates stock, records event ID + result outbox atomically
  -> inventory outbox publisher sends inventory.reservations
  -> Order Service updates status; Notification Service records the outcome
```

Kafka delivery is at least once. Outbox rows can be published again after a crash, so consumers deduplicate on event IDs. Inventory uses a database row lock to prevent concurrent reservations from overselling a SKU. The notification database also enforces a unique source event ID.

## Repository layout

```text
contracts/                 Shared versioned event records
services/order-service/    Order API, persistence, and order outbox
services/inventory-service/Stock reservation consumer and result outbox
services/notification-service/Outcome consumer and notification API
docker-compose.yml         Redpanda, three PostgreSQL databases, and services
```

The notification service records a demo notification instead of sending email or SMS. Secrets and database credentials in Compose are local-development values only.
