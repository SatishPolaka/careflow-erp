output "controller_instance_id" {
  description = "EC2 instance ID for the private Jenkins controller."
  value       = aws_instance.controller.id
}

output "controller_private_ip" {
  description = "Private IP address for the Jenkins controller."
  value       = aws_instance.controller.private_ip
}

output "controller_security_group_id" {
  description = "Security group ID for the Jenkins controller."
  value       = aws_security_group.controller.id
}

output "agent_instance_id" {
  description = "EC2 instance ID for the private Jenkins build agent."
  value       = aws_instance.agent.id
}

output "agent_private_ip" {
  description = "Private IP address for the Jenkins build agent."
  value       = aws_instance.agent.private_ip
}
