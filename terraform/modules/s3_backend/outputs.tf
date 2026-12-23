output "bucket_name" {
  description = "S3 bucket name for Terraform remote state."
  value       = aws_s3_bucket.state.bucket
}

output "bucket_region" {
  description = "AWS region containing the state bucket."
  value       = var.aws_region
}
