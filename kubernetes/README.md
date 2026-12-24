# Deploy CareFlow to EKS (nonprod)

This deployment targets the `careflow-dev` EKS cluster. Services are `ClusterIP` only; no public load balancer or domain is created. For an initial check, access the frontend through `kubectl port-forward`.

For the automated CI/CD flow, use the [Jenkins and Argo CD guide](../devops/jenkins/README.md). The manual image-push and Helm commands below are for initial setup or a deliberate manual deployment; when Argo CD is managing the release, change the GitOps values and let Argo CD sync rather than running Helm against the same release.

The chart preserves the startup dependencies used by Docker Compose: database-owning services start first, downstream services wait on their health endpoints, and the gateway waits for all backend services. The RDS instance must be `available` before deploying.

## Prerequisites

- AWS CLI v2, Docker Desktop, `kubectl`, and Helm 3
- A working AWS CLI identity for account `331220047086`
- EKS cluster created by `terraform/environments/nonprod`

In PowerShell, use `aws.exe` if the `aws` command resolves to another program:

```powershell
aws.exe sts get-caller-identity
```

Run Terraform commands from `terraform/environments/nonprod`.

## 1. Create the IRSA role and application secret

The Terraform configuration now includes an OIDC provider, a role restricted to the External Secrets Operator service account, and a Secrets Manager secret for application credentials. The role can read only the RDS-managed master secret and the application secret.

Review and apply these Terraform additions:

```powershell
terraform plan
terraform apply
```

Terraform creates the application secret without a secret value. Retrieve its name:

```powershell
terraform output -raw application_secret_name
```

In AWS Secrets Manager, open that secret and set its value to a JSON object with these keys:

```json
{
  "jwtSecret": "<random value of at least 32 characters>",
  "serviceToken": "<random service token>",
  "adminPassword": "<strong initial admin password>",
  "grafanaAdminUser": "<Grafana administrator username>",
  "grafanaAdminPassword": "<strong Grafana administrator password>"
}
```

Enter real random values in the AWS console. Do not put secret values in Terraform files, Helm values, or Git.

## 2. Install External Secrets Operator

Get the IRSA role ARN:

```powershell
$roleArn = terraform output -raw external_secrets_role_arn
```

Copy `external-secrets-values.yaml.example` to `external-secrets-values.yaml`, replace `REPLACE_WITH_TERRAFORM_OUTPUT` with `$roleArn`, and save it. Then install the operator and its CRDs:

```powershell
Copy-Item ..\..\..\kubernetes\external-secrets-values.yaml.example ..\..\..\kubernetes\external-secrets-values.yaml
notepad ..\..\..\kubernetes\external-secrets-values.yaml
helm repo add external-secrets https://charts.external-secrets.io
helm repo update
helm upgrade --install external-secrets external-secrets/external-secrets `
  --namespace external-secrets --create-namespace `
  --values ..\..\..\kubernetes\external-secrets-values.yaml
kubectl wait --for=condition=Established crd/clustersecretstores.external-secrets.io --timeout=120s
kubectl wait --for=condition=Established crd/externalsecrets.external-secrets.io --timeout=120s
```

## 3. Build and push application images

From the repository root, run:

```powershell
.\kubernetes\push-images.ps1
```

The script builds and pushes all 11 images using a unique timestamp tag and the ECR URLs in Terraform state. Note the tag printed at the end; the ECR repositories are immutable, so use a new tag for each build.

## 4. Configure and install the app chart

From `terraform/environments/nonprod`, get the values needed by the chart:

```powershell
$repositories = terraform output -json ecr_repository_urls | ConvertFrom-Json
$registry = ($repositories.'auth-service' -split "/")[0]
$databaseHost = terraform output -raw database_endpoint
$databaseSecretArn = terraform output -raw database_master_secret_arn
$applicationSecretArn = terraform output -raw application_secret_arn
```

Copy `values-nonprod.yaml.example` to `values-nonprod.yaml`. Set:

- `image.registry` to `$registry`
- `image.tag` to the tag printed by `push-images.ps1`
- `database.host` to `$databaseHost`
- `database.credentialsSecretArn` to `$databaseSecretArn`
- `applicationSecretArn` to `$applicationSecretArn`

Install the chart after saving the file:

```powershell
helm upgrade --install careflow ..\..\..\kubernetes\helm\careflow `
  --namespace careflow-dev --create-namespace `
  --values ..\..\..\kubernetes\helm\careflow\values-nonprod.yaml `
  --wait --timeout 20m
kubectl get pods -n careflow-dev
```

The chart creates internal services, External Secrets resources, and single-replica deployments. It does not expose a public endpoint.
It also creates the `monitoring` namespace and synchronizes the Grafana administrator credentials there from Secrets Manager. The Prometheus ServiceMonitor remains disabled until the Prometheus Operator is installed.

## 5. Open the frontend locally

Keep this command running, then browse to <http://localhost:5173>:

```powershell
kubectl port-forward -n careflow-dev svc/careflow-frontend 5173:80
```

To inspect deployment status:

```powershell
kubectl get deployments,services,externalsecrets -n careflow-dev
kubectl logs -n careflow-dev deployment/api-gateway
```

## Cost and cleanup

This deployment uses the existing EKS, RDS, NAT Gateway, and ECR resources. These continue to incur charges while provisioned. When finished testing, remove the application release first:

```powershell
helm uninstall careflow --namespace careflow-dev
```

Then, when you intend to delete the nonproduction AWS environment and its database data, run `terraform destroy` from `terraform/environments/nonprod`. The separate S3 state bucket is not part of that destroy.
