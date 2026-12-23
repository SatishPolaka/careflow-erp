# CareFlow ERP

CareFlow ERP is a healthcare supply-chain management application built as a React web client backed by Java microservices. It brings customer, product, order, inventory, purchasing, billing, pricing, contract, and authentication areas into one platform.

> **Project status:** The application and its AWS infrastructure are under active development. The local Docker Compose stack is the supported way to run the full application today.

## What’s in the repository

| Area | Components |
| --- | --- |
| Web application | React, TypeScript, Vite, Tailwind CSS |
| Backend | Java 25, Spring Boot microservices, Spring Cloud Gateway |
| Data | PostgreSQL 16, Flyway migrations and seed data |
| Local development | Docker Compose |
| AWS infrastructure | Modular Terraform for VPC, EKS, ECR, RDS, Secrets Manager, IRSA, and S3 state |

### Services

The browser uses the frontend at port `5173`. Nginx proxies `/api/` requests to the API gateway at port `8080`, which routes them to the backend services.

| Service | Local port | API area |
| --- | ---: | --- |
| API gateway | 8080 | Routes `/api/v1/*` requests |
| Authentication | 8089 | `/api/v1/auth/**` |
| Customers | 8081 | `/api/v1/customers/**` |
| Products | 8082 | `/api/v1/products/**`, `/api/v1/lookups/**` |
| Orders | 8083 | `/api/v1/orders/**` |
| Inventory | 8084 | `/api/v1/inventory/**`, `/api/v1/warehouses/**` |
| Purchasing | 8085 | `/api/v1/suppliers/**`, `/api/v1/purchase-orders/**` |
| Billing | 8086 | `/api/v1/invoices/**` |
| Pricing | 8087 | `/api/v1/price-books/**`, `/api/v1/price-rules/**`, `/api/v1/pricing/**` |
| Contracts | 8088 | `/api/v1/contracts/**` |

The Compose configuration binds these ports to localhost. Service-specific database migrations and seed scripts are under [`database/`](./database/).

## Run locally with Docker Compose

### Prerequisites

- Docker Desktop with Docker Compose v2
- Enough free disk space to build and run the service images

### Start the stack

From the repository root, create a local environment file and replace the example values with strong, unique secrets:

```powershell
Copy-Item .env.example .env
notepad .env
```

Then build and start the application:

```powershell
docker compose up --build -d
docker compose ps
```

Wait for the services to report healthy, then open:

- Web application: <http://localhost:5173>
- API gateway health: <http://localhost:8080/actuator/health>

The initial administrator username is `admin`; set its password using `CAREFLOW_ADMIN_PASSWORD` in `.env`.

### Useful commands

```powershell
# Follow logs for all services, or add a service name such as api-gateway
docker compose logs -f

# Stop containers; keep the PostgreSQL data volume
docker compose down

# Stop containers and permanently delete the local PostgreSQL data
docker compose down -v
```

Do not commit `.env` or use the sample values from `.env.example` outside local development and CI.

## Configuration

The root `.env` file is read by Docker Compose and is ignored by Git.

| Variable | Purpose |
| --- | --- |
| `CAREFLOW_DB_PASSWORD` | Local PostgreSQL password |
| `CAREFLOW_JWT_SECRET` | Secret used to sign and validate JWTs; use a random value of at least 32 characters |
| `CAREFLOW_SERVICE_TOKEN` | Shared service authentication token |
| `CAREFLOW_ADMIN_PASSWORD` | Password for the initial `admin` account |
| `IMAGE_NAMESPACE` | Optional container image namespace; defaults to `satishpolaka` |
| `IMAGE_TAG` | Optional image tag; defaults to `1.0.0` |

## Development checks

The frontend package provides build and lint scripts:

```powershell
Set-Location frontend\careflow-web
npm ci
npm run build
npm run lint
```

Each backend service has its own Maven project under `backend/`. For example:

```powershell
mvn -f backend\customer-service\pom.xml test
```

The [Compose smoke workflow definition](./.github/workflows/compose-smoke.yml.bak) is currently disabled because of its `.bak` extension; GitHub Actions will not run it unless it is restored as a `.yml` workflow.

## AWS infrastructure

Terraform is organized into reusable modules and separate environment roots. The current configuration provides a bootstrap for the S3 state bucket and a nonproduction infrastructure root. It provisions AWS infrastructure, but does not yet deploy the application workloads to Kubernetes.

See the [Terraform guide](./terraform/README.md) for setup, remote state, configuration, and apply/destroy instructions. The [EKS deployment guide](./kubernetes/README.md) covers publishing images and deploying to Kubernetes. The [Jenkins guide](./devops/jenkins/README.md) covers the repository’s CI/CD setup.
