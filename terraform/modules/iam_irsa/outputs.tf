output "role_arn" {
  description = "IRSA role ARN for the trusted Kubernetes service account."
  value       = aws_iam_role.this.arn
}

output "oidc_provider_arn" {
  description = "IAM OIDC provider ARN for the EKS cluster."
  value       = aws_iam_openid_connect_provider.eks.arn
}
