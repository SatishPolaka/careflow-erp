output "repository_urls" {
  description = "ECR URLs indexed by application service name."
  value       = { for name, repository in aws_ecr_repository.application : name => repository.repository_url }
}

output "repository_arns" {
  description = "ECR repository ARNs indexed by application service name."
  value       = { for name, repository in aws_ecr_repository.application : name => repository.arn }
}
