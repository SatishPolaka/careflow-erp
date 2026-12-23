output "vpc_id" {
  description = "ID of the VPC."
  value       = aws_vpc.this.id
}

output "availability_zones" {
  description = "Availability Zones used by the VPC."
  value       = local.availability_zones
}

output "public_subnet_ids" {
  description = "Public subnet IDs, ordered by Availability Zone."
  value       = [for az in local.availability_zones : aws_subnet.public[az].id]
}

output "private_subnet_ids" {
  description = "Private subnet IDs, ordered by Availability Zone."
  value       = [for az in local.availability_zones : aws_subnet.private[az].id]
}

output "private_subnet_cidrs" {
  description = "Private subnet CIDR ranges, ordered by Availability Zone."
  value       = [for az in local.availability_zones : aws_subnet.private[az].cidr_block]
}

output "jenkins_agent_security_group_id" {
  description = "Security group to attach to the dedicated Jenkins EC2 agent."
  value       = aws_security_group.jenkins_agent.id
}
