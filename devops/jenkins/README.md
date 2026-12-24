# Jenkins CI/CD to AWS

The root `Jenkinsfile` builds and tests the application, publishes immutable commit/build-tagged images to private CareFlow ECR repositories, and commits the desired image tag to the GitOps values file. Argo CD watches that file and deploys the Helm release to EKS. Jenkins does not have EKS access.

## Provision the Jenkins agent identity and network access

From `terraform/environments/nonprod`, review and apply the Terraform changes:

```powershell
terraform plan
terraform apply
terraform output -raw jenkins_agent_role_arn
terraform output -raw jenkins_agent_instance_profile_name
terraform output -raw jenkins_agent_security_group_id
terraform output -json jenkins_agent_private_subnet_ids
```

The Terraform execution identity needs permission to create the agent role and instance profile. Review the plan before applying.

Create a dedicated Linux Jenkins EC2 agent in one of the returned private subnets. Attach the returned instance profile and security group. The security group has no inbound rules; configure the agent to connect outbound to its Jenkins controller without opening SSH or agent ports to the internet. Its egress uses the VPC NAT gateway.

The instance profile grants ECR push access only to the CareFlow repositories. It has no EKS permissions; Argo CD is responsible for deploying workloads.

Install External Secrets Operator and populate the application secret in Secrets Manager as described in the [EKS deployment guide](../../kubernetes/README.md). Argo CD deploys the app release; it does not install the operator or create secret values.

## Configure Jenkins

Install the Pipeline: Multibranch and GitHub Branch Source plugins. Configure the repository's Multibranch Pipeline to discover **only `main`**; do not run pull-request or untrusted branch jobs on this AWS-authorized agent. Assign the EC2 agent the label `careflow-linux-docker`.

Install these tools on the agent:

- JDK 25
- Maven 3.9 or later
- Node.js 22 and npm
- Docker Engine with Docker Compose v2.20 or later
- AWS CLI v2
- `curl`

Give the agent enough memory and disk for the backend tests and full Compose stack, and configure one executor to avoid concurrent builds sharing published ports and the Docker daemon. Prefer an inbound WebSocket agent connection and require IMDSv2 on the EC2 instance.

Add a Jenkins username/password credential named `careflow-gitops-writer`. Use a fine-grained GitHub token restricted to this repository with permission to push the generated deployment-values commit to `main`. Do not put the token in the Jenkinsfile or environment variables. If `main` is protected, use the repository's approved automation/PR policy rather than bypassing branch protection.

Configure these non-secret Jenkins environment variables from Terraform outputs:

| Variable | Value |
| --- | --- |
| `CAREFLOW_DATABASE_HOST` | `terraform output -raw database_endpoint` |
| `CAREFLOW_DATABASE_SECRET_ARN` | `terraform output -raw database_master_secret_arn` |
| `CAREFLOW_APPLICATION_SECRET_ARN` | `terraform output -raw application_secret_arn` |

Do not configure AWS access keys in Jenkins. The agent's EC2 instance profile provides AWS credentials. The pipeline checks that it is operating in account `331220047086` and logs in to ECR using a short-lived token.

The Jenkinsfile uses the commit SHA plus Jenkins build number as the image tag, so each push gets a unique tag compatible with the immutable ECR repositories. Only the `main` branch publishes images and updates GitOps. Its generated commit changes only `kubernetes/helm/careflow/values-gitops.yaml`; Jenkins skips rebuilding that bot-authored tag-only commit to prevent a CI loop. The `.env.example` file supplies non-secret values for CI tests; Jenkins never reads the developer's `.env`. PostgreSQL is used only for the temporary Compose smoke test and is not published.

## Configure Argo CD

Install Argo CD into the EKS cluster after Terraform has created the cluster. Install External Secrets Operator and populate the AWS secrets before syncing the CareFlow app. Run the initial Jenkins build first; it creates `kubernetes/helm/careflow/values-gitops.yaml` with the current ECR tag and non-secret Terraform output values.

If the GitHub repository is private, configure Argo CD with read-only repository credentials. Do not reuse the Jenkins write token; Argo CD only needs to read the chart and GitOps values.

From the repository root, install Argo CD and create the application:

```powershell
helm repo add argo https://argoproj.github.io/argo-helm
helm repo update
helm upgrade --install argocd argo/argo-cd `
  --namespace argocd --create-namespace --wait
kubectl apply -f gitops/argocd/careflow-dev.yaml
kubectl get applications -n argocd
```

The Argo CD application tracks `main`, renders the Helm chart from `kubernetes/helm/careflow`, and automatically syncs changes to the `careflow-dev` namespace. It prunes removed resources and self-heals manual drift. The chart includes a cluster-scoped `ClusterSecretStore`, so review and restrict Argo CD's cluster permissions according to your security requirements.

## Pipeline behavior and cleanup

The pipeline validates Compose configuration, runs backend tests and frontend lint/build, builds all application images, starts the Compose stack for health and login smoke checks, pushes the 11 app images to private ECR, and commits the new immutable image tag and deployment values to GitHub. Argo CD observes the commit and applies the Helm release to EKS. The Compose project, temporary database volume, and Docker credentials are cleaned up after each run.

The EC2 agent and VPC NAT gateway incur AWS charges while running. The CI role is limited to pushing to this account's CareFlow ECR repositories; review the access policy before applying Terraform.
