# Delivery Dispatch

Delivery Dispatch is a greenfield logistics platform for local businesses, SaaS tenants, and self-hosted/community deployments. The system is planned as a modular monorepo with a Spring Boot backend, React master console, Flutter role-based mobile app, PostgreSQL/PostGIS, Google Maps provider integration, realtime tracking, no-app checkpoint links, offline sync, and optional cloud relay.

## Repository Map

- `backend/` - Spring Boot modular monolith and API contracts.
- `web/` - React master management and dispatch console.
- `mobile/` - Flutter role-based mobile app scaffold.
- `infra/` - Docker Compose, database, cache, and local service wiring.
- `docs/` - Architecture, sync, security, deployment, and continuation notes.
- `PLAN.md` - Original product plan.

## Local Setup

Prerequisites:

- Java 21
- Maven 3.9+ or a Maven wrapper added later
- Node.js 22+
- Flutter 3.41+
- Docker Desktop

Start infrastructure:

```bash
docker compose up -d postgres redis minio
```

Run backend after Maven is available:

```bash
cd backend
mvn -Plocal spring-boot:run
```

The local profile includes Spring Boot DevTools. Backend changes auto-restart after your IDE recompiles changed Java/resources into `backend/target/classes`; in IntelliJ IDEA, enable automatic build or press Build Project after edits. LiveReload is enabled for local browser refresh support when a LiveReload browser extension is installed.

For local phone testing, the local backend binds to `0.0.0.0:8080` and the Vite dev server binds to `0.0.0.0:5173`. Find your machine IPv4 address with `ipconfig`, set **Settings -> Public base URL** to `http://YOUR_LAN_IP:8080`, save it, then generate a tracking link. The Dispatch and Tracking pages show a checkpoint QR code that opens `/checkpoint/{token}` on your phone.

Default local login after Flyway startup:

```text
Email: admin@delivery.local
Password: admin123
Role: ORG_ADMIN
```

Backend Spring profiles can be selected through matching Maven profiles:

```bash
mvn -Plocal spring-boot:run
mvn -Ptest test
mvn -Pself-host spring-boot:run
mvn -Psaas package
```

Profile-specific configuration lives in:

- `backend/src/main/resources/application-local.yml`
- `backend/src/main/resources/application-test.yml`
- `backend/src/main/resources/application-self-host.yml`
- `backend/src/main/resources/application-saas.yml`

Run web:

```bash
cd web
npm install
npm run dev
```

By default the Vite dev server proxies `/api` to `http://localhost:8080`. If the backend runs somewhere else, set:

```bash
VITE_API_BASE_URL=http://localhost:8080 npm run dev
```

The web console currently exercises these backend flows end to end:

- Load system profile, tenant, analytics, and orders.
- Create an order.
- Move an order through pickup, out-for-delivery, delivered, and failed-attempt statuses.
- Record a GPS tracking event.
- Generate a signed no-app tracking/checkpoint link.
- Open `/track/{token}` or `/checkpoint/{token}` publicly.
- Submit a no-app checkpoint with OTP, note, location, and proof placeholders.
- Push a mobile/offline sync event.
- Create a warehouse scan and draft invoice from the authenticated console.

For public-IP testing in self-host mode:

```bash
cd backend
DISPATCH_PUBLIC_BASE_URL=http://YOUR_PUBLIC_IP:8080 mvn -Pself-host spring-boot:run
```

The self-host profile binds the server to `0.0.0.0` by default, so generated public tracking links can use a LAN/public IP. Use HTTPS and a reverse proxy before production exposure.

## Windows Installer Scaffold

The initial Inno Setup scaffold lives in `packaging/windows`.

Build assets for Spring Boot:

```bash
cd web
npm run build:backend
```

Package backend:

```bash
cd backend
mvn -Pself-host package
```

Then place the jar, Java runtime, and PostgreSQL/PostGIS payload under `packaging/windows/payload/` and run:

```bash
cd packaging/windows
iscc DeliveryDispatch.iss
```

Run mobile:

```bash
cd mobile
flutter pub get
flutter run
```

## Environment Profiles

- `local` - Developer machine with Docker Compose dependencies.
- `saas` - Hosted multi-tenant deployment.
- `self-host` - Local/community deployment where the host can be source of truth.
- `test` - Automated test profile with isolated test storage.

## Current Implementation State

This commit establishes the first working skeleton: repo structure, Spring Boot API surface, provider contracts, database migrations, React operational shell, Flutter role shell, Docker Compose, and continuation documentation. The business modules are intentionally represented as thin vertical slices and contracts so future agents can safely expand without redesigning the platform.

Continue from [docs/CONTINUATION.md](docs/CONTINUATION.md).
