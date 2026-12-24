output "aws_region" {
  description = "Region containing the CareFlow nonproduction infrastructure."
  value       = var.aws_region
}

output "eks_cluster_name" {
  description = "Name of the EKS cluster."
  value       = module.eks.cluster_name
}

output "eks_cluster_endpoint" {
  description = "Kubernetes API endpoint restricted to cluster_admin_cidrs."
  value       = module.eks.cluster_endpoint
}

output "update_kubeconfig_command" {
  description = "Command to configure kubectl for this EKS cluster."
  value       = "aws eks update-kubeconfig --region ${var.aws_region} --name ${module.eks.cluster_name}"
}

output "ecr_repository_urls" {
  description = "ECR URLs for the CareFlow application images."
  value       = module.ecr.repository_urls
}

output "database_endpoint" {
  description = "Private RDS PostgreSQL endpoint."
  value       = module.rds.database_endpoint
}

output "database_port" {
  description = "RDS PostgreSQL port."
  value       = module.rds.database_port
}

output "database_name" {
  description = "Initial PostgreSQL database name."
  value       = module.rds.database_name
}

output "database_master_secret_arn" {
  description = "AWS Secrets Manager ARN for the RDS-managed master credentials."
  value       = module.rds.database_master_secret_arn
}

output "application_secret_name" {
  description = "Secrets Manager secret name for application JWT, service, and bootstrap-admin values."
  value       = module.secrets.application_secret_name
}

output "application_secret_arn" {
  description = "Secrets Manager ARN for application credentials."
  value       = module.secrets.application_secret_arn
}

output "external_secrets_role_arn" {
  description = "IRSA role ARN for the External Secrets Operator service account."
  value       = module.external_secrets_irsa.role_arn
}

output "jenkins_agent_role_arn" {
  description = "IAM role ARN to attach to the dedicated Jenkins EC2 agent."
  value       = module.jenkins_agent.role_arn
}

output "jenkins_agent_instance_profile_name" {
  description = "Instance profile name for the Jenkins EC2 agent."
  value       = module.jenkins_agent.instance_profile_name
}

output "jenkins_agent_security_group_id" {
  description = "Security group to attach to the Jenkins EC2 agent in the private VPC."
  value       = module.vpc.jenkins_agent_security_group_id
}

output "jenkins_agent_private_subnet_ids" {
  description = "Private subnet IDs used for the Jenkins controller and agent."
  value       = module.vpc.private_subnet_ids
}

output "jenkins_controller_instance_id" {
  description = "EC2 instance ID for the private Jenkins controller."
  value       = module.jenkins_ec2.controller_instance_id
}

output "jenkins_controller_private_ip" {
  description = "Private IP address for the Jenkins controller."
  value       = module.jenkins_ec2.controller_private_ip
}

output "jenkins_agent_instance_id" {
  description = "EC2 instance ID for the private Jenkins build agent."
  value       = module.jenkins_ec2.agent_instance_id
}

output "jenkins_agent_private_ip" {
  description = "Private IP address for the Jenkins build agent."
  value       = module.jenkins_ec2.agent_private_ip
}
