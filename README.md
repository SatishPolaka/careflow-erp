# careflow-erp
Enterprise Healthcare Supply Chain Management Platform

[![M8ven Score](https://m8ven.ai/badge/mcp/satishpolaka-docker-mcp-server-xntequ?v=96a3bdb8c165ac59a1083701c30daebe)](https://m8ven.ai/mcp/satishpolaka-docker-mcp-server-xntequ?s=readme)

## Run the application with Docker Compose

Docker Desktop with Docker Compose v2 is required. If `.env` does not already exist, create it from the example and replace the sample values:

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
```

Start the database, backend services, API gateway, and frontend:

```powershell
docker compose up --build -d
docker compose ps
```

Open the frontend at `http://localhost:5173`; API requests are proxied through the gateway at `http://localhost:8080`. View startup logs with `docker compose logs -f`. Use `docker compose down` to stop the stack; the PostgreSQL volume is retained. `docker compose down -v` also deletes the database data.

See [devops/jenkins/README.md](./devops/jenkins/README.md) for the CI/CD pipeline setup.
