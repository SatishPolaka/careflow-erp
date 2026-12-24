variable "project_name" {
  description = "Lowercase project prefix used in AWS resource names."
  type        = string
}

variable "environment" {
  description = "Resource-name environment label."
  type        = string
}

variable "vpc_id" {
  description = "VPC in which to place the Jenkins instances."
  type        = string
}

variable "private_subnet_ids" {
  description = "Private subnets in which to place the Jenkins instances."
  type        = list(string)

  validation {
    condition     = length(var.private_subnet_ids) > 0
    error_message = "At least one private subnet is required."
  }
}

variable "jenkins_agent_security_group_id" {
  description = "Security group attached to the outbound-only Jenkins agent."
  type        = string
}

variable "jenkins_agent_instance_profile" {
  description = "Instance profile granting the agent ECR push and SSM access."
  type        = string
}

variable "controller_instance_type" {
  description = "EC2 instance type for the Jenkins controller."
  type        = string
}

variable "agent_instance_type" {
  description = "EC2 instance type for the Docker build agent."
  type        = string
}

variable "controller_root_volume_size" {
  description = "Encrypted root volume size for the Jenkins controller in GiB."
  type        = number
}

variable "agent_root_volume_size" {
  description = "Encrypted root volume size for the Jenkins agent in GiB."
  type        = number
}

variable "tags" {
  description = "Tags applied to Jenkins resources."
  type        = map(string)
  default     = {}
}
