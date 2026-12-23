output "database_endpoint" {
  description = "Private RDS PostgreSQL endpoint."
  value       = aws_db_instance.postgres.address
}

output "database_port" {
  description = "RDS PostgreSQL port."
  value       = aws_db_instance.postgres.port
}

output "database_name" {
  description = "Initial PostgreSQL database name."
  value       = aws_db_instance.postgres.db_name
}

output "database_master_secret_arn" {
  description = "AWS Secrets Manager ARN for RDS-managed master credentials."
  value       = aws_db_instance.postgres.master_user_secret[0].secret_arn
}
