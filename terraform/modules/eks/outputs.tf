output "cluster_name" {
  description = "Name of the EKS cluster."
  value       = aws_eks_cluster.this.name
}

output "cluster_arn" {
  description = "ARN of the EKS cluster."
  value       = aws_eks_cluster.this.arn
}

output "cluster_endpoint" {
  description = "Kubernetes API endpoint."
  value       = aws_eks_cluster.this.endpoint
}

output "oidc_issuer_url" {
  description = "OIDC issuer URL used for IAM Roles for Service Accounts."
  value       = aws_eks_cluster.this.identity[0].oidc[0].issuer
}
