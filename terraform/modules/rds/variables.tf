variable "project_name" {
  description = "Lowercase project prefix used in AWS resource names."
  type        = string
}

variable "environment" {
  description = "Deployment environment name."
  type        = string
}

variable "vpc_id" {
  description = "VPC in which to create the database security group."
  type        = string
}

variable "private_subnet_ids" {
  description = "Private subnet IDs for the RDS subnet group."
  type        = list(string)
}

variable "private_subnet_cidrs" {
  description = "Private subnet CIDRs allowed to connect to PostgreSQL."
  type        = list(string)
}

variable "database_name" {
  description = "Initial PostgreSQL database name."
  type        = string
}

variable "database_username" {
  description = "RDS master username; AWS manages its password in Secrets Manager."
  type        = string
}

variable "database_instance_class" {
  description = "RDS PostgreSQL instance class."
  type        = string
}

variable "database_allocated_storage" {
  description = "Initial RDS storage size in GiB."
  type        = number
}

variable "database_max_allocated_storage" {
  description = "Maximum RDS autoscaled storage size in GiB."
  type        = number
}

variable "database_multi_az" {
  description = "Whether to enable a Multi-AZ RDS deployment."
  type        = bool
}

variable "database_skip_final_snapshot" {
  description = "Whether to skip the final snapshot when destroying RDS."
  type        = bool
}

variable "tags" {
  description = "Tags applied to RDS resources."
  type        = map(string)
  default     = {}
}
