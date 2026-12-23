# Architecture Diagram

CareFlow is a React web application backed by Java 25 Spring Boot services. In AWS nonproduction, the services run inside EKS private subnets, use private RDS PostgreSQL, and are not exposed through a public application load balancer or Ingress.

## Application Architecture

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
```mermaid
flowchart TD
    subgraph Access["Client Access"]
        aBrowser["Web browser"]
        aKubectl["kubectl port-forward"]
    end
    subgraph ControlPlane["EKS Control Plane"]
        aApi["EKS API endpoint"]
    end
    subgraph Vpc["CareFlow AWS VPC"]
        subgraph Private["Private Subnets"]
            aNodes["EKS managed node group"]
            subgraph Workloads["Kubernetes Workloads"]
                aFrontendService["Frontend ClusterIP service"]
                aFrontend["React frontend and Nginx"]
                aGatewayService["Gateway ClusterIP service"]
                aGateway["Spring Cloud Gateway"]
                aServices["Nine Spring Boot domain services"]
                aOperator["External Secrets Operator"]
                aK8sSecrets["Kubernetes Secrets"]
            end
            aDatabase[("Private RDS PostgreSQL 16")]
        end
        subgraph Public["Public Subnet"]
            aNat["NAT Gateway"]
            aIgw["Internet Gateway"]
        end
    end
    aEcr["Amazon ECR"]
    aSecrets["AWS Secrets Manager"]
    aInternet["AWS public APIs and internet"]

    aBrowser -->|"localhost port 5173"| aKubectl
    aKubectl -->|"restricted HTTPS tunnel"| aApi
    aApi -->|"port-forward to service"| aFrontendService
    aFrontendService -->|"selects pod"| aFrontend
    aFrontend -->|"proxy /api/"| aGatewayService
    aGatewayService -->|"ClusterIP port 8080"| aGateway
    aGateway -->|"route by API path"| aServices
    aServices -->|"private SQL port 5432"| aDatabase
    aOperator -->|"AWS API request"| aNat
    aIgw -->|"outbound HTTPS"| aSecrets
    aSecrets -->|"secret values"| aOperator
    aOperator -->|"sync credentials"| aK8sSecrets
    aK8sSecrets -->|"inject into pods"| aServices
    aNodes -->|"outbound requests"| aNat
    aNat -->|"public route"| aIgw
    aIgw -->|"egress only"| aInternet
    aIgw -->|"outbound HTTPS"| aEcr
    aEcr -->|"image layers"| aNodes
```

The application entry path is `browser -> kubectl port-forward -> EKS API -> frontend ClusterIP service -> frontend pod`. The EKS API has private access and restricted public access; the chart itself has no public Ingress, load balancer, or domain. The frontend container serves the built React files with Nginx and proxies `/api/` to the gateway. Responses return through the same path.

The gateway routes API paths to the internal domain services using Kubernetes service DNS. Services call their configured dependencies over HTTP and connect directly to RDS over PostgreSQL port `5432`. The shared database contains service-specific schemas managed by Flyway. RDS is not publicly accessible; its security group permits PostgreSQL traffic from the private application subnets.

EKS nodes and private workloads use the NAT Gateway and Internet Gateway for outbound access to public AWS APIs and other Internet destinations when no VPC endpoint is configured. EKS nodes pull container images from ECR using their IAM role. External Secrets Operator assumes its IRSA role to read the selected database and application secrets from Secrets Manager, then creates Kubernetes Secrets consumed by pods.

When configured, the separate delivery path is GitHub `main` to a Jenkins controller and private agent. The agent builds and tests the app, pushes images to ECR, and deploys with Helm through the EKS API on port `443`. The Terraform module creates the agent role, profile, and network access only; the EC2 agent and Jenkins controller are provisioned separately.

### Technology Stack Summary

| Layer | Technology | Version | Purpose |
| --- | --- | --- | --- |
| User interface | React, TypeScript, Vite | `^19.3.1`, `~7.0.2`, `^8.4.3` | Browser-based ERP screens and API client |
| Web serving | Nginx | `nginx:alpine` image tag | Serves static UI and proxies `/api/` |
| API gateway | Spring Cloud Gateway | Spring Boot 3.5.16, Spring Cloud 2025.0.3 | Path-based routing and gateway security |
| Domain APIs | Java and Spring Boot | Java 25, Spring Boot 3.5.16 | Authentication and ERP domain operations |
| Persistence | PostgreSQL and Flyway | PostgreSQL 16 | Shared database with service-specific schemas and migrations |
| Container orchestration | Amazon EKS, Kubernetes, Helm | Configured by Terraform and chart | Runs frontend, gateway, domain services, and internal services |
| Container registry | Amazon ECR | AWS managed | Stores the 11 application images |
| Secrets | AWS Secrets Manager, External Secrets Operator, IRSA | AWS managed | Supplies database and application credentials to pods |
| Infrastructure as code | Terraform | Version constraint in Terraform files | Creates AWS network, runtime, data, registry, and IAM resources |

### Data Storage & External Services

The nine backend services use one PostgreSQL database instance with service-specific schemas and Flyway migration locations. The database is in private subnets and uses credentials managed by RDS and AWS Secrets Manager. External Secrets Operator reads those credentials and the application JWT, service-token, and bootstrap-admin values into Kubernetes Secrets. ECR stores application images. No message broker, cache, or application-level third-party API integration is configured in the inspected deployment files.

### Key Architectural Decisions

- The API gateway is the application routing boundary; domain services are internal `ClusterIP` services and are not directly exposed to the Internet.
- Services use synchronous HTTP for configured service-to-service calls and own their database schemas and Flyway migrations within a shared PostgreSQL instance.
- Secrets are externalized through Secrets Manager and IRSA. The Jenkins agent role is separate from application pods; it has nonproduction EKS cluster-admin permissions because the Helm chart includes a cluster-scoped `ClusterSecretStore`.

### Terraform Module Inventory

| Module | Responsibility |
| --- | --- |
| `vpc` | VPC, public and private subnets, route tables, Internet Gateway, NAT Gateway, Jenkins agent security group |
| `eks` | EKS control plane, managed node group, restricted public API access, private API access |
| `ecr` | 11 immutable image repositories, image scanning, lifecycle policy |
| `rds` | Private encrypted PostgreSQL instance, subnet group, database security group |
| `secrets` | Application secret resource in AWS Secrets Manager |
| `iam_irsa` | OIDC provider and External Secrets Operator role limited to configured secret ARNs |
| `iam_jenkins_agent` | EC2 role and instance profile, ECR push permission, nonproduction EKS access; does not create an EC2 instance |
| `s3_backend` | Private, encrypted, versioned Terraform state bucket |

## Component Relationships

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
```mermaid
flowchart LR
    subgraph Presentation["Presentation"]
        cBrowser["Browser"]
        cFrontend["careflow-frontend"]
        cGateway["api-gateway"]
    end
    subgraph Services["Domain Services"]
        cAuth["auth-service"]
        cCustomer["customer-service"]
        cProduct["product-service"]
        cOrder["order-service"]
        cInventory["inventory-service"]
        cPurchasing["purchasing-service"]
        cBilling["billing-service"]
        cPricing["pricing-service"]
        cContract["contract-service"]
    end
    subgraph Data["Data Access"]
        cPostgres[("PostgreSQL service schemas")]
    end
    subgraph CrossCutting["Cross-Cutting Security"]
        cSecurity["JWT and service-token validation"]
    end

    cBrowser -->|"loads UI and calls API"| cFrontend
    cFrontend -->|"proxies /api/"| cGateway
    cGateway -->|"routes auth paths"| cAuth
    cGateway -->|"routes customer paths"| cCustomer
    cGateway -->|"routes product paths"| cProduct
    cGateway -->|"routes order paths"| cOrder
    cGateway -->|"routes inventory paths"| cInventory
    cGateway -->|"routes purchasing paths"| cPurchasing
    cGateway -->|"routes billing paths"| cBilling
    cGateway -->|"routes pricing paths"| cPricing
    cGateway -->|"routes contract paths"| cContract
    cOrder -->|"HTTP customer lookup"| cCustomer
    cOrder -->|"HTTP product lookup"| cProduct
    cInventory -->|"HTTP product lookup"| cProduct
    cPurchasing -->|"HTTP product lookup"| cProduct
    cPurchasing -->|"HTTP inventory lookup"| cInventory
    cBilling -->|"HTTP order lookup"| cOrder
    cPricing -->|"HTTP product lookup"| cProduct
    cContract -->|"HTTP product lookup"| cProduct
    cAuth -->|"Flyway and SQL"| cPostgres
    cCustomer -->|"Flyway and SQL"| cPostgres
    cProduct -->|"Flyway and SQL"| cPostgres
    cOrder -->|"Flyway and SQL"| cPostgres
    cInventory -->|"Flyway and SQL"| cPostgres
    cPurchasing -->|"Flyway and SQL"| cPostgres
    cBilling -->|"Flyway and SQL"| cPostgres
    cPricing -->|"Flyway and SQL"| cPostgres
    cContract -->|"Flyway and SQL"| cPostgres
    cSecurity -.->|"protects API routes"| cGateway
    cSecurity -.->|"protects domain APIs"| cAuth
    cSecurity -.->|"protects domain APIs"| cCustomer
    cSecurity -.->|"protects domain APIs"| cProduct
    cSecurity -.->|"protects domain APIs"| cOrder
    cSecurity -.->|"protects domain APIs"| cInventory
    cSecurity -.->|"protects domain APIs"| cPurchasing
    cSecurity -.->|"protects domain APIs"| cBilling
    cSecurity -.->|"protects domain APIs"| cPricing
    cSecurity -.->|"protects domain APIs"| cContract
```

### Component Inventory

| Component | Layer | Type | Responsibility |
| --- | --- | --- | --- |
| `careflow-frontend` | Presentation | React SPA and Nginx | Displays the UI and proxies API requests |
| `api-gateway` | API routing | Spring Cloud Gateway | Routes API paths to domain services |
| `auth-service` | Domain | Spring Boot service | Authentication endpoints and auth data |
| `customer-service` | Domain | Spring Boot service | Customer records and customer schema |
| `product-service` | Domain | Spring Boot service | Products, lookups, and product schema |
| `order-service` | Domain | Spring Boot service | Orders and customer/product lookups |
| `inventory-service` | Domain | Spring Boot service | Inventory, warehouses, and product lookup |
| `purchasing-service` | Domain | Spring Boot service | Suppliers, purchase orders, product/inventory lookups |
| `billing-service` | Domain | Spring Boot service | Invoices and order lookup |
| `pricing-service` | Domain | Spring Boot service | Price books, rules, and product lookup |
| `contract-service` | Domain | Spring Boot service | Contracts and product lookup |
| PostgreSQL | Data access | RDS database | Persists service-specific schemas |
| Flyway | Data access | Migration tool | Applies service-specific schema migrations and seed data |
| JWT and service-token validation | Cross-cutting | Security filters/configuration | Protects gateway and service APIs |
