output "application_secret_name" {
  description = "Secrets Manager name for application credentials."
  value       = aws_secretsmanager_secret.application.name
}

output "application_secret_arn" {
  description = "Secrets Manager ARN for application credentials."
  value       = aws_secretsmanager_secret.application.arn
}
