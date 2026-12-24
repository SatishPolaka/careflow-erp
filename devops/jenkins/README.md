# Jenkins CI/CD to AWS

The root `Jenkinsfile` builds and tests the application, publishes immutable commit/build-tagged images to private CareFlow ECR repositories, and commits the desired image tag to the GitOps values file. Argo CD watches that file and deploys the Helm release to EKS. Jenkins does not have EKS access.

## Provision the Jenkins controller and agent

From `terraform/environments/nonprod`, review the complete environment plan:

```powershell
terraform plan
```

The plan includes the rest of the nonproduction environment, not only Jenkins. Review the EKS, RDS, NAT Gateway, and EC2 costs before applying. When approved, apply the plan:

```powershell
terraform apply
```

Terraform creates two Amazon Linux 2023 EC2 instances in the private subnet: a Jenkins controller and a separate Docker build agent. Both use encrypted root volumes and require IMDSv2. Neither receives a public IP. The controller accepts TCP 8080 only from the agent security group; administer both instances through AWS Systems Manager Session Manager. The controller role has SSM permissions only. The agent role has ECR push permissions scoped to the CareFlow repositories plus SSM access.

Retrieve the instance details:

```powershell
terraform output -raw jenkins_controller_instance_id
terraform output -raw jenkins_controller_private_ip
terraform output -raw jenkins_agent_instance_id
terraform output -raw jenkins_agent_private_ip
terraform output -raw jenkins_agent_role_arn
terraform output -raw jenkins_agent_instance_profile_name
terraform output -raw jenkins_agent_security_group_id
terraform output -json jenkins_agent_private_subnet_ids
```

The controller user data installs Jenkins LTS with Java 21. To reach the Jenkins setup UI without opening inbound network access, start an SSM port-forward session:

```powershell
$controllerId = terraform output -raw jenkins_controller_instance_id
$parameters = @{ portNumber = @("8080"); localPortNumber = @("8080") } | ConvertTo-Json -Compress
aws ssm start-session --target $controllerId `
  --document-name AWS-StartPortForwardingSession `
  --parameters $parameters
```

Open <http://localhost:8080> while the session is running. Retrieve the initial setup password in a separate SSM session to the controller:

```powershell
$controllerId = terraform output -raw jenkins_controller_instance_id
aws ssm start-session --target $controllerId
sudo cat /var/lib/jenkins/secrets/initialAdminPassword
```

The agent user data installs Docker Engine, Git, and curl; add the remaining tools listed below through SSM before configuring it as a Jenkins inbound WebSocket node. Use the `careflow-linux-docker` label and one executor. Keep the node secret in Jenkins/instance-local protected configuration, never Terraform, Git, or user data. The agent connects outbound to the controller on port 8080; no inbound SSH or agent port is opened.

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

Install Argo CD into the EKS cluster after Terraform has created the cluster. Install External Secrets Operator and populate the AWS secrets before syncing the CareFlow app. Include the Grafana username and password keys documented in the [EKS deployment guide](../../kubernetes/README.md). Run the initial Jenkins build first; it creates `kubernetes/helm/careflow/values-gitops.yaml` with the current ECR tag and non-secret Terraform output values.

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

After the CareFlow app is healthy and its Grafana ExternalSecret is Ready, install the monitoring application:

```powershell
kubectl wait --for=condition=Ready externalsecret/careflow-grafana-admin `
  --namespace monitoring --timeout=5m
kubectl apply -f monitoring/argocd/application.yaml
kubectl get applications -n argocd
```

The pinned `kube-prometheus-stack` deployment keeps Grafana and Prometheus internal, uses seven-day Prometheus retention, and does not create persistent storage. Access Grafana only through `kubectl port-forward -n monitoring svc/monitoring-grafana 3000:80`. After the stack is healthy, apply the dashboard and Prometheus-rule Argo CD applications:

```powershell
kubectl apply -f monitoring/argocd/grafana-dashboards.yaml
kubectl apply -f monitoring/argocd/prometheus-rules.yaml
kubectl get applications -n argocd
```

Once the monitoring application has installed the Prometheus Operator CRDs, set the Jenkins environment variable `CAREFLOW_PROMETHEUS_ENABLED=true` and run the next trusted `main` build. This enables the CareFlow ServiceMonitor only after its CRD is available. The default is `false`.

## Pipeline behavior and cleanup

The pipeline validates Compose configuration, runs backend tests and frontend lint/build, runs the source and container security scans defined in `security/`, builds and scans all application images, starts the Compose stack for health and login smoke checks, pushes the 11 app images to private ECR, and commits the new immutable image tag and deployment values to GitHub. Gitleaks and Trivy versions are pinned in those scripts; high or critical findings fail the pipeline. Argo CD observes the commit and applies the Helm release to EKS. The Compose project, temporary database volume, Docker credentials, and Trivy cache are cleaned up after each run. CloudWatch log ingestion and monitoring workloads add AWS and EKS resource costs.

The EC2 agent and VPC NAT gateway incur AWS charges while running. The CI role is limited to pushing to this account's CareFlow ECR repositories; review the access policy before applying Terraform.
