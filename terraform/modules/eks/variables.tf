variable "project_name" {
  description = "Lowercase project prefix used in AWS resource names."
  type        = string
}

variable "environment" {
  description = "Deployment environment name."
  type        = string
}

variable "kubernetes_version" {
  description = "EKS Kubernetes minor version."
  type        = string
}

variable "private_subnet_ids" {
  description = "Private subnets in which to place the EKS cluster and nodes."
  type        = list(string)
}

variable "cluster_admin_cidrs" {
  description = "Trusted IPv4 CIDRs allowed to access the public EKS API endpoint."
  type        = list(string)
}

variable "jenkins_agent_security_group_id" {
  description = "Security group attached to the dedicated Jenkins agent in this VPC."
  type        = string
}

variable "node_instance_types" {
  description = "EC2 instance types for the managed node group."
  type        = list(string)
}

variable "node_min_size" {
  description = "Minimum number of worker nodes."
  type        = number
}

variable "node_desired_size" {
  description = "Initial number of worker nodes."
  type        = number
}

variable "node_max_size" {
  description = "Maximum number of worker nodes."
  type        = number
}

variable "tags" {
  description = "Tags applied to EKS resources."
  type        = map(string)
  default     = {}
}
