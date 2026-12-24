# CareFlow ERP

CareFlow ERP is a healthcare supply-chain management application built as a React web client backed by Java microservices. It brings customer, product, order, inventory, purchasing, billing, pricing, contract, and authentication areas into one platform.

> **Deployment model:** Use Docker Compose for local development. The AWS nonproduction configuration targets EKS, Helm, private RDS, and ECR. The current Helm chart has no public Ingress or load balancer; test access is through `kubectl port-forward`.

## What’s in the repository

| Area | Components |
| --- | --- |
| Web application | React, TypeScript, Vite, Tailwind CSS |
| Backend | Java 25, Spring Boot microservices, Spring Cloud Gateway |
| Data | PostgreSQL 16, Flyway migrations and seed data |
| Local development | Docker Compose |
| AWS infrastructure | Modular Terraform for VPC, EKS, ECR, RDS, Secrets Manager, IRSA, and S3 state |
| Delivery | Jenkins CI, Argo CD GitOps CD, Helm |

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

## Architecture and network traffic

The browser UI is served by Nginx in the frontend container. Nginx serves the React files and forwards `/api/` requests to Spring Cloud Gateway. The gateway routes requests to the matching domain service.

### AWS nonproduction traffic

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
```mermaid
flowchart LR
    Browser["Browser"]
    Kubectl["kubectl port-forward"]
    EKSAPI["EKS API endpoint"]
    ECR["Amazon ECR"]
    SecretsManager["AWS Secrets Manager"]
    Internet["Internet and AWS public APIs"]

    subgraph VPC["CareFlow AWS VPC"]
        subgraph Private["Private subnets"]
            FrontService["Frontend ClusterIP service"]
            Frontend["React frontend served by Nginx"]
            GatewayService["Gateway ClusterIP service"]
            Gateway["Spring Cloud Gateway"]
            DomainServices["Nine Spring Boot domain services"]
            RDS[("Private RDS PostgreSQL 16")]
            Nodes["EKS worker nodes"]
            ESO["External Secrets Operator"]
            K8sSecrets["Kubernetes Secrets"]
        end
        subgraph Public["Public subnet"]
            NAT["NAT Gateway"]
            IGW["Internet Gateway"]
        end
    end

    Browser -->|"open localhost port 5173"| Kubectl
    Kubectl -->|"restricted HTTPS tunnel"| EKSAPI
    EKSAPI -->|"port-forward to service"| FrontService
    FrontService -->|"selects frontend pod"| Frontend
    Frontend -->|"proxy /api/"| GatewayService
    GatewayService -->|"cluster DNS port 8080"| Gateway
    Gateway -->|"route by API path"| DomainServices
    DomainServices -->|"private SQL port 5432"| RDS
    ESO -->|"AWS API request"| NAT
    IGW -->|"outbound HTTPS"| SecretsManager
    SecretsManager -->|"secret values"| ESO
    ESO -->|"sync credentials"| K8sSecrets
    K8sSecrets -->|"inject into pods"| DomainServices
    Nodes -->|"outbound requests"| NAT
    NAT -->|"public route"| IGW
    IGW -->|"egress only"| Internet
    IGW -->|"outbound HTTPS"| ECR
    ECR -->|"image layers"| Nodes
```

The app has **no internet-facing application endpoint** in this configuration. The EKS API has private access and restricted public access; `kubectl port-forward` carries the test browser connection through that API to the frontend service. Responses return over the same connection. From the frontend, requests travel through Nginx and the gateway to internal `ClusterIP` services. Domain services connect directly to private RDS over PostgreSQL port `5432`.

Private-subnet outbound traffic, including calls to AWS APIs without VPC endpoints, uses the NAT Gateway in a public subnet and then the Internet Gateway. EKS nodes use their IAM role to pull images from ECR. External Secrets Operator uses IRSA to read the configured Secrets Manager values and writes Kubernetes Secrets for the application pods.

For local Docker Compose, the browser enters through `localhost:5173`. Nginx forwards API traffic to the gateway on the Compose bridge network; services use Docker DNS to reach each other and PostgreSQL. Published container ports are bound to `127.0.0.1`, not all host interfaces.

### Application modules

| Module | Responsibility |
| --- | --- |
| `careflow-frontend` | React and TypeScript user interface, served by Nginx |
| `api-gateway` | Routes `/api/v1/*` paths and applies gateway security |
| `auth-service` | Login and authentication endpoints |
| `customer-service` | Customer records |
| `product-service` | Product and lookup data |
| `order-service` | Orders; calls customer and product services |
| `inventory-service` | Inventory and warehouses; calls product service |
| `purchasing-service` | Suppliers and purchase orders; calls product and inventory services |
| `billing-service` | Invoices; calls order service |
| `pricing-service` | Price books and rules; calls product service |
| `contract-service` | Contracts; calls product service |

The backend services use Spring Boot and Java 25. Each service has Flyway migrations and a service-specific PostgreSQL schema in the shared `careflow_erp` database.

### AWS Terraform modules

| Module | Responsibility |
| --- | --- |
| `vpc` | VPC, public and private subnets, routes, Internet Gateway, NAT Gateway, and Jenkins agent security group |
| `eks` | EKS control plane and managed node group; enables private API access and restricts public API access |
| `ecr` | Container repositories for the 11 app images |
| `rds` | Private, encrypted PostgreSQL database and its security group |
| `secrets` | Application secret in AWS Secrets Manager |
| `iam_irsa` | IAM role allowing External Secrets Operator to read only configured secrets |
| `iam_jenkins_agent` | Jenkins agent role, instance profile, and ECR push access; does not create EC2 or grant EKS access |
| `s3_backend` | Private, encrypted, versioned S3 bucket for Terraform state |

The Jenkins pipeline is defined in [`Jenkinsfile`](./Jenkinsfile). The controller and agent EC2 instances are not provisioned by these Terraform modules. Jenkins has ECR push access only and does not have Kubernetes deployment permissions.

The target delivery path is GitHub `main` to Jenkins; Jenkins tests the app, pushes versioned images to private ECR, and commits the image tag to the GitOps values file. Argo CD watches that Git state and deploys the Helm chart to EKS. The agent initiates outbound connections and has no inbound security-group rules.

See the [detailed architecture diagrams](./.github/modernize/assessment/engines/facts/architecture-diagram.md) for the application layers and service relationships.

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

Terraform is organized into reusable modules and separate environment roots. The bootstrap root creates the S3 state bucket; the nonproduction root creates the VPC, EKS, ECR, RDS, Secrets Manager, and IAM resources. The Helm chart deploys the 11 application services to EKS as internal `ClusterIP` services; it does not create a public Ingress or load balancer.

See the [Terraform guide](./terraform/README.md) for setup, remote state, configuration, and apply/destroy instructions. The [EKS deployment guide](./kubernetes/README.md) covers publishing images and deploying to Kubernetes. The [Jenkins guide](./devops/jenkins/README.md) covers the CI/CD setup.

## Visual architecture

![CareFlow AWS nonproduction architecture](./documentation/architecture/careflow-aws-architecture.svg)
