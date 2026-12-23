output "state_bucket_name" {
  description = "S3 bucket name to use in the nonprod backend configuration."
  value       = module.s3_backend.bucket_name
}

output "state_bucket_region" {
  description = "AWS region containing the state bucket."
  value       = module.s3_backend.bucket_region
}
