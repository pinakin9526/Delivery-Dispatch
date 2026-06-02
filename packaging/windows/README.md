# Windows Installer Packaging

This folder contains the first installer scaffold for a local Delivery Dispatch host.

## Intended Installer Behavior

- Install bundled Java runtime.
- Install or run bundled PostgreSQL 16 + PostGIS payload.
- Create the `dispatch` database and enable PostGIS.
- Install the Spring Boot jar as either:
  - a Windows service, or
  - a launcher-started local process.
- Serve the built React app from Spring Boot at `http://localhost:8080`.
- Open the browser after startup.
- Allow public no-app links by setting:
  - `server.address=0.0.0.0`
  - `dispatch.public-base-url=http://PUBLIC_IP:8080`

## Build Flow

```powershell
cd web
npm run build:backend

cd ..\backend
mvn -Pself-host package

cd ..\packaging\windows
iscc DeliveryDispatch.iss
```

## Payloads To Add Before Producing A Real Installer

- `payload\jre\` - Temurin Java runtime.
- `payload\postgres\` - PostgreSQL/PostGIS installer or extracted runtime.
- `payload\backend\delivery-dispatch.jar` - packaged Spring Boot app.
- `payload\scripts\` - install/start/stop/init scripts.
