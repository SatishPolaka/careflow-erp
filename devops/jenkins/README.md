# Jenkins CI/CD to AWS

The root `Jenkinsfile` builds and tests the application, publishes immutable commit/build-tagged images to the CareFlow ECR repositories, and deploys the `careflow-dev` Helm release to EKS.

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

The Terraform execution identity needs permission to create the agent role and instance profile, EKS access entry/policy association, and the VPC security-group rule. Review the plan before applying.

Create a dedicated Linux Jenkins EC2 agent in one of the returned private subnets. Attach the returned instance profile and security group. The security group has no inbound rules; configure the agent to connect to its Jenkins controller without opening SSH or agent ports to the internet. Its egress uses the VPC NAT gateway. Terraform permits that security group to reach the EKS API over the private endpoint.

The instance profile grants ECR push access only to the CareFlow repositories and `eks:DescribeCluster`. Its EKS access entry grants cluster-admin permissions on this nonproduction cluster because the deployment chart manages both namespaced resources and a `ClusterSecretStore`. Keep this agent dedicated to trusted deployment jobs.

Before the first Jenkins deployment, install External Secrets Operator and populate the application secret in Secrets Manager as described in the [EKS deployment guide](../../kubernetes/README.md). Jenkins deploys the app release; it does not install the operator or create secret values.

## Configure Jenkins

Install the Pipeline: Multibranch and GitHub Branch Source plugins. Configure the repository's Multibranch Pipeline to discover **only `main`**; do not run pull-request or untrusted branch jobs on this AWS-authorized agent. Assign the EC2 agent the label `careflow-linux-docker`.

Install these tools on the agent:

- JDK 25
- Maven 3.9 or later
- Node.js 22 and npm
- Docker Engine with Docker Compose v2.20 or later
- AWS CLI v2
- `kubectl` and Helm
- `curl`

Give the agent enough memory and disk for the backend tests and full Compose stack, and configure one executor to avoid concurrent builds sharing published ports and the Docker daemon. Prefer an inbound WebSocket agent connection and require IMDSv2 on the EC2 instance.

Configure these non-secret Jenkins environment variables from Terraform outputs:

| Variable | Value |
| --- | --- |
| `CAREFLOW_DATABASE_HOST` | `terraform output -raw database_endpoint` |
| `CAREFLOW_DATABASE_SECRET_ARN` | `terraform output -raw database_master_secret_arn` |
| `CAREFLOW_APPLICATION_SECRET_ARN` | `terraform output -raw application_secret_arn` |

Do not configure AWS access keys in Jenkins. The agent's EC2 instance profile provides AWS credentials. The pipeline checks that it is operating in account `331220047086`, logs in to ECR using a short-lived token, then updates kubeconfig and deploys to `careflow-dev`.

The Jenkinsfile uses the commit SHA plus Jenkins build number as the image tag, so each push gets a unique tag compatible with the immutable ECR repositories. Only the `main` branch publishes images and deploys. The `.env.example` file supplies non-secret values for CI tests; Jenkins never reads the developer's `.env`. PostgreSQL is used only for the temporary Compose smoke test and is not published.

## Pipeline behavior and cleanup

The pipeline validates Compose configuration, runs backend tests and frontend lint/build, builds all application images, starts the Compose stack for health and login smoke checks, pushes the 11 app images to ECR, and runs `helm upgrade --install` against the nonproduction EKS cluster. The Compose project, temporary database volume, Docker credentials, and temporary kubeconfig are cleaned up after each run.

The EC2 agent and VPC NAT gateway incur AWS charges while running. The CI role is limited to this account's CareFlow ECR repositories and the nonproduction EKS cluster; review the access policy before applying Terraform.
