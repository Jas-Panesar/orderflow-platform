# OrderFlow — Event-Driven Order Fulfillment

OrderFlow is a locally runnable microservices project built with Java 21 and Spring Boot. An order moves asynchronously through inventory reservation and a recorded notification outcome.

## Services

| Service | Responsibility | Local URL |
| --- | --- | --- |
| Order Service | Accepts orders, exposes order status, and publishes `OrderCreated` from a PostgreSQL outbox | `http://localhost:8081` |
| Inventory Service | Reserves stock, deduplicates consumed order events, and publishes reservation outcomes from its outbox | `http://localhost:8082` |
| Notification Service | Consumes reservation outcomes and stores a notification record | `http://localhost:8083` |
| Redpanda | Kafka-compatible event broker | `localhost:19092` |

Each service owns a separate PostgreSQL database. Flyway creates the schema and seeds seven inventory SKUs, including a monitor with limited stock for rejection examples.

## Run locally

Requirements: Docker Desktop with Compose and enough memory for Redpanda plus the three application containers.

```powershell
cd orderflow-platform
docker compose up --build
```

Place an order using a seeded SKU:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/orders `
  -ContentType 'application/json' -Body '{"sku":"COFFEE-MUG","quantity":2}'
```

The response initially has `PROCESSING` status. Poll its `id` at `GET /api/orders/{id}` until it becomes `CONFIRMED` or `REJECTED`. Inspect recorded outcomes at `GET http://localhost:8083/api/notifications`.

Try a rejection with `MONITOR-27` and quantity `4` (only three are seeded). A nonexistent SKU also produces a rejected order. Initial stock is in `services/inventory-service/src/main/resources/db/migration/V1__create_inventory.sql`; additional items are added by later Flyway migrations.

Health endpoints are available at `/actuator/health` on each service. Stop the stack with `docker compose down`; add `-v` if you also want to delete the local PostgreSQL data.

## Web dashboard

The React dashboard is in `web/`. Start the backend stack, then run `npm install` and `npm run dev` from that directory. It submits orders, filters recent activity, and polls order status every four seconds.

The production dashboard is [orderflow-dashboard-nine.vercel.app](https://orderflow-dashboard-nine.vercel.app). The Order Service's `ORDERFLOW_CORS_ALLOWED_ORIGINS` variable must include the dashboard origin and `http://localhost:5173` for local development.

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

## Deploy on Railway

The Compose stack is for local development. Railway does not run this Compose file directly; create each app and database as a Railway service.

1. Create one PostgreSQL service. Railway's free trial limits the project to five services; OrderFlow still keeps separate order, inventory, and notification databases inside this one PostgreSQL server.
2. Add a Railway service from this repository named `redpanda`, keeping the repository root as the build context and setting `RAILWAY_DOCKERFILE_PATH=/services/redpanda/Dockerfile`. Attach a volume at `/var/lib/redpanda/data` so broker data survives restarts.
3. Add three Railway services from this repository for Order, Inventory, and Notification. Keep the repository root as each build context so the builds can include the shared `contracts` module. Set `RAILWAY_DOCKERFILE_PATH` to `/services/order-service/Dockerfile`, `/services/inventory-service/Dockerfile`, and `/services/notification-service/Dockerfile` for the matching services.
4. Set Order Service's database variables to the Railway PostgreSQL service: `DB_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}`, `DB_ADMIN_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/postgres`, `DB_USER=${{Postgres.PGUSER}}`, `DB_PASSWORD=${{Postgres.PGPASSWORD}}`, and `ORDERFLOW_DATABASE_BOOTSTRAP_ENABLED=true`. At startup it creates the separate `orderflow_inventory` and `orderflow_notifications` databases if missing. Set Inventory's `DB_URL` to `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/orderflow_inventory`, and Notification's to `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/orderflow_notifications`; both use the same referenced `DB_USER` and `DB_PASSWORD`.
5. Set `KAFKA_BOOTSTRAP_SERVERS=redpanda.railway.internal:9092` on all three app services. The Railway Redpanda service uses the single-node development configuration in `services/redpanda/Dockerfile`; use Redpanda Cloud with TLS/SASL if you want a separately managed broker.
6. Generate a public domain for Order Service and use `/actuator/health` as its deployment health check. Inventory and Notification can remain private unless you want to call the notifications endpoint from outside Railway.

7. Deploy the `web/` directory to Vercel as a separate project. Set `ORDERFLOW_CORS_ALLOWED_ORIGINS` on Order Service to the comma-separated list of the Vercel dashboard origin and `http://localhost:5173`.

Do not commit cloud credentials. Keep them in Railway's variable editor. Railway resource usage can incur charges.

## Repository layout

```text
contracts/                 Shared versioned event records
services/order-service/    Order API, persistence, and order outbox
services/inventory-service/Stock reservation consumer and result outbox
services/notification-service/Outcome consumer and notification API
docker-compose.yml         Redpanda, three PostgreSQL databases, and services
web/                       React order operations dashboard
```

The notification service records a demo notification instead of sending email or SMS. Secrets and database credentials in Compose are local-development values only.
