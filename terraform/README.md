# CareFlow ERP AWS Terraform

Terraform is organized into reusable resource modules and environment-specific root configurations:

```text
terraform/
├── modules/
│   ├── vpc/
│   ├── eks/
│   ├── ecr/
│   ├── rds/
│   ├── s3_backend/
│   ├── secrets/
│   ├── iam_irsa/
│   └── iam_jenkins_agent/
└── environments/
    ├── bootstrap/   # Creates the S3 state bucket; keeps its own state locally
    └── nonprod/     # Dev environment root; stores its state remotely in S3
```

The modules contain reusable AWS resources. Each environment root supplies its own values and calls the required modules. The nonproduction root includes an IRSA role for External Secrets Operator, application-secret metadata, and a dedicated Jenkins EC2 agent role/profile. The Jenkins role can publish to CareFlow ECR repositories and deploy to the nonproduction EKS cluster. Terraform provisions the role and network access, not the Jenkins EC2 instance. The `prod`, ALB ingress, and Route 53/ACM modules are deferred until their account, DNS, and availability requirements are defined. Kubernetes workloads are managed separately; see the [EKS deployment guide](../kubernetes/README.md).

## Prerequisites

- Terraform 1.10 or later (for native S3 state locking).
- AWS CLI configured with an authorized account and region.
- Permissions to create the resources in the selected environment, create the state bucket, and pass the required IAM roles.

Use AWS IAM Identity Center/SSO where possible. Do not put credentials in Terraform files or commit them:

```powershell
aws.exe configure sso
aws.exe sso login --profile careflow-dev
$env:AWS_PROFILE = "careflow-dev"
aws.exe sts get-caller-identity
```

## 1. Bootstrap the remote state bucket

The bucket cannot be created using itself as a backend on the first run. The bootstrap root therefore uses Terraform's default local backend. Keep its local state file secure and backed up.

From the repository root:

```powershell
Set-Location terraform\environments\bootstrap
Copy-Item terraform.tfvars.example terraform.tfvars
terraform init
terraform plan
terraform apply
terraform output -raw state_bucket_name
```

The state bucket name includes the prefix, AWS account ID, and region. The bucket has versioning, AES-256 server-side encryption, public access blocked, and an HTTPS-only bucket policy. The bootstrap configuration will not empty or delete the bucket automatically.

## 2. Configure and apply nonproduction

While still in the bootstrap directory, copy the backend example into the nonprod environment and set its bucket value to the bootstrap output:

```powershell
Copy-Item ..\nonprod\backend.s3.hcl.example ..\nonprod\backend.s3.hcl
notepad ..\nonprod\backend.s3.hcl
Set-Location ..\nonprod
Copy-Item terraform.tfvars.example terraform.tfvars
notepad terraform.tfvars
```

Replace `203.0.113.10/32` with your own trusted public IPv4 CIDR in `/32` notation. This is a documentation-only example address and will not allow your connection. Do not use `0.0.0.0/0`. Confirm the chosen EKS Kubernetes version is in standard support in the selected region.

Initialize the S3 backend, then inspect the plan before applying:

```powershell
terraform init -backend-config=backend.s3.hcl
terraform fmt -check
terraform validate
terraform plan
terraform apply
```

The backend uses Terraform's native S3 lockfile (`use_lockfile = true`) rather than a DynamoDB lock table. The AWS principal needs read/write/delete access to the state object and its `.tflock` object. If a local nonprod state already exists, use `terraform init -migrate-state -backend-config=backend.s3.hcl` to move it to S3.

Destroy the short-lived nonproduction infrastructure with:

```powershell
terraform destroy
```

This deletes the RDS data without a final snapshot and deletes its automated backups. The remote state bucket is separate and remains in place after this destroy.

## What is provisioned

- A two-AZ VPC with public/private subnets and one cost-saving NAT Gateway.
- An EKS cluster with a managed node group; defaults are two `t3.large` nodes.
- Private, single-AZ PostgreSQL RDS; AWS manages its master password in Secrets Manager.
- Eleven immutable ECR repositories with push-time scanning and a 15-image retention policy.
- An EKS OIDC provider, an IRSA role scoped to the RDS and application secrets, and application-secret metadata.
- A Jenkins agent instance profile with scoped ECR push access, a dedicated security group, and nonprod EKS access. Its Kubernetes access is cluster-admin on this one nonproduction cluster; keep the agent and its Jenkins job restricted to trusted `main` builds.

This is a cost-conscious development baseline, not a highly available production design. EKS control plane, nodes, RDS, NAT, and S3 state storage can incur charges while provisioned. Destroying the nonprod root also removes its ECR repositories and images.

## Interview summary

“I keep Terraform code modular and environment-specific: reusable VPC, EKS, ECR, RDS, Secrets Manager, and IRSA modules are called by a nonproduction root, while a separate bootstrap root creates a versioned, encrypted S3 backend. Each environment can have an isolated state key, and the same modules can be reused for production once its requirements and account are established.”
