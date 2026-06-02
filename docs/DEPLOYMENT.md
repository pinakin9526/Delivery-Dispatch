# Deployment

## Local

Use Docker Compose for Postgres/PostGIS, Redis, and MinIO:

```bash
docker compose up -d postgres redis minio
```

Run apps separately during development:

```bash
cd backend && mvn -Plocal spring-boot:run
cd web && npm install && npm run dev
cd mobile && flutter pub get && flutter run
```

Backend profiles:

```bash
mvn -Plocal spring-boot:run
mvn -Ptest test
mvn -Pself-host spring-boot:run
mvn -Psaas package
```

## SaaS

- Managed PostgreSQL with PostGIS.
- Object storage for proof/document media.
- Redis-compatible queue/cache if realtime scaling requires it.
- Load-balanced backend.
- Static web deployment.
- Provider-backed messaging, payments, maps, and push.

## Self-Host

- Docker Compose install.
- Local Postgres/PostGIS and local/object storage.
- Local network mobile pairing by base URL/QR.
- Backup and restore commands.
- Optional cloud relay enabled by config, not required.

## Missing Before Production

- Maven wrapper or guaranteed Maven install.
- Secret management.
- TLS and domain setup.
- Backup retention policy.
- Observability stack.
- CI/CD pipelines.
