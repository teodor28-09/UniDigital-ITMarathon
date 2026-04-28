**Project Overview**
- **Backend**: Spring Boot application located in `Backend/`.
- **Frontend**: Vite + React application located in `Frontend/`.

**Prerequisites**
- **Docker**: Docker engine running (required for the backend Docker Compose flow).
- **Node.js & npm**: Installed to run the frontend (`npm` commands).
- **Java JDK (optional)**: Java 17+ if you prefer running the backend locally without Docker.

**Run Backend (database with Docker Compose; run Spring Boot from IDE or Maven)**

- This repository uses Docker Compose only to run the Postgres database used by the backend. The Spring Boot application itself is intended to be started from your IDE (Run/Debug button) or via the Maven wrapper.

- To start the database (Postgres) with Docker Compose from the `Backend` folder:

```bash
cd Backend
# Start the database container(s) defined in Backend/docker-compose.yml
docker compose up -d

# (Older Docker setups may still use the hyphenated command)
docker-compose up -d
```

- View logs for the running containers:

```bash
cd Backend
docker compose logs -f
```

- Stop and remove the compose containers:

```bash
cd Backend
docker compose down
```

- Start the Spring Boot application:

- From your IDE: Use the Run/Debug button (e.g., IntelliJ, Eclipse) to start the Spring Boot application.
- From the command line (Java required):

```bash
cd Backend
./mvnw spring-boot:run
# or with a local Maven installation
mvn spring-boot:run
```

- Make sure `JAVA_HOME` points to a compatible JDK (Java 17+ recommended).

Notes:
- The Docker Compose file is `Backend/docker-compose.yml` and is used mainly to host the Postgres data service. Ensure the Docker daemon is running before starting the DB container(s).
- The backend typically listens on port `8080` (check `Backend/src/main/resources/application.yaml` for overrides).

**Run Frontend (development)**
- From the `Frontend` folder, install dependencies and start the Vite dev server:

```bash
cd Frontend
npm install
npm run dev
```

- The dev server typically runs on port `5173` (Vite default). Open the URL printed in the terminal (for example `http://localhost:5173`).

**Ports & Connectivity**
- Frontend dev server: usually `5173`.
- Backend Spring Boot: usually `8080`.
- If the frontend talks to the backend, update the frontend API base URL in `Frontend/src/lib/api.ts` or set any environment variables used by the frontend to point to `http://localhost:8080` (or wherever the backend is exposed).

**Troubleshooting**
- "Docker not running": start your Docker Desktop / service.
- "Port already in use": check which service uses the port and stop it, or change the port in the service config.
- Backend fails to connect to DB: check the DB service in `Backend/docker-compose.yml` and the connection settings in `Backend/src/main/resources/application.yaml`.
- Permission error on `./mvnw`: make the wrapper executable: `chmod +x ./mvnw`.

**Useful Commands**
- Start frontend dev server:

```bash
cd Frontend && npm install && npm run dev
```

- Start database with Docker Compose:

```bash
cd Backend && docker compose up --build -d
```

- Stop database Docker Compose:

```bash
cd Backend && docker compose down
```

**Where to look for config and code**
- Backend Spring Boot config: `Backend/src/main/resources/application.yaml`
- Docker Compose file: `Backend/docker-compose.yml`
- Frontend entry & API client: `Frontend/src/main.tsx` and `Frontend/src/lib/api.ts`


