output "role_arn" {
  description = "IAM role ARN to attach to the dedicated Jenkins EC2 agent."
  value       = aws_iam_role.this.arn
}

output "instance_profile_name" {
  description = "Instance profile name for the Jenkins EC2 agent."
  value       = aws_iam_instance_profile.this.name
}
