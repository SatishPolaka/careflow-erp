variable "aws_region" {
  description = "AWS region for the CareFlow nonproduction environment."
  type        = string
  default     = "ap-south-1"
}

variable "project_name" {
  description = "Lowercase project prefix used in AWS resource names."
  type        = string
  default     = "careflow"

  validation {
    condition     = can(regex("^[a-z][a-z0-9-]{1,39}$", var.project_name))
    error_message = "project_name must be 2-40 lowercase letters, digits, or hyphens and start with a letter."
  }
}

variable "environment" {
  description = "Resource-name environment label for this nonproduction root."
  type        = string
  default     = "dev"

  validation {
    condition     = can(regex("^[a-z][a-z0-9-]{0,15}$", var.environment))
    error_message = "environment must be 1-16 lowercase letters, digits, or hyphens and start with a letter."
  }
}

variable "kubernetes_version" {
  description = "EKS Kubernetes minor version; select one in standard support for the region."
  type        = string
  default     = "1.37"
}

variable "vpc_cidr" {
  description = "IPv4 CIDR range for the EKS VPC."
  type        = string
  default     = "10.40.0.0/16"
}

variable "availability_zone_count" {
  description = "Number of Availability Zones used by the VPC and EKS cluster."
  type        = number
  default     = 2

  validation {
    condition     = var.availability_zone_count >= 2 && var.availability_zone_count <= 3
    error_message = "Use two or three Availability Zones."
  }
}

variable "cluster_admin_cidrs" {
  description = "Trusted IPv4 CIDRs allowed to access the public EKS Kubernetes API endpoint."
  type        = list(string)

  validation {
    condition = (
      length(var.cluster_admin_cidrs) > 0 &&
      alltrue([for cidr in var.cluster_admin_cidrs : can(cidrhost(cidr, 0))]) &&
      !contains(var.cluster_admin_cidrs, "0.0.0.0/0")
    )
    error_message = "Provide at least one valid, restricted IPv4 CIDR; do not allow 0.0.0.0/0."
  }
}

variable "node_instance_types" {
  description = "EC2 instance types for the EKS managed node group."
  type        = list(string)
  default     = ["t3.large"]
}

variable "node_min_size" {
  description = "Minimum number of EKS worker nodes."
  type        = number
  default     = 1
}

variable "node_desired_size" {
  description = "Initial number of EKS worker nodes."
  type        = number
  default     = 2

  validation {
    condition     = var.node_desired_size >= var.node_min_size && var.node_desired_size <= var.node_max_size
    error_message = "node_desired_size must be between node_min_size and node_max_size."
  }
}

variable "node_max_size" {
  description = "Maximum number of EKS worker nodes."
  type        = number
  default     = 3
}

variable "database_name" {
  description = "Initial PostgreSQL database name."
  type        = string
  default     = "careflow_erp"
}

variable "database_username" {
  description = "RDS master username; AWS manages its password in Secrets Manager."
  type        = string
  default     = "careflow_admin"
}

variable "database_instance_class" {
  description = "RDS PostgreSQL instance class for nonproduction."
  type        = string
  default     = "db.t4g.small"
}

variable "database_allocated_storage" {
  description = "Initial RDS storage size in GiB."
  type        = number
  default     = 20
}

variable "database_max_allocated_storage" {
  description = "Maximum RDS autoscaled storage size in GiB."
  type        = number
  default     = 100
}

variable "database_multi_az" {
  description = "Enable a Multi-AZ RDS deployment; disabled by default to limit cost."
  type        = bool
  default     = false
}

variable "database_skip_final_snapshot" {
  description = "Skip the RDS final snapshot on destroy, deleting the database data."
  type        = bool
  default     = true
}

variable "jenkins_controller_instance_type" {
  description = "EC2 instance type for the private Jenkins controller."
  type        = string
  default     = "t3.medium"
}

variable "jenkins_agent_instance_type" {
  description = "EC2 instance type for the private Docker build agent."
  type        = string
  default     = "t3.xlarge"
}

variable "jenkins_controller_root_volume_size" {
  description = "Encrypted Jenkins controller root volume size in GiB."
  type        = number
  default     = 40

  validation {
    condition     = var.jenkins_controller_root_volume_size >= 20
    error_message = "The Jenkins controller root volume must be at least 20 GiB."
  }
}

variable "jenkins_agent_root_volume_size" {
  description = "Encrypted Jenkins build agent root volume size in GiB."
  type        = number
  default     = 100

  validation {
    condition     = var.jenkins_agent_root_volume_size >= 40
    error_message = "The Jenkins build agent root volume must be at least 40 GiB."
  }
}

variable "tags" {
  description = "Additional tags applied to nonproduction resources."
  type        = map(string)
  default     = {}
}
