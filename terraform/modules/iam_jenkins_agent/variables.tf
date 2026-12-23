variable "project_name" {
  description = "Lowercase project prefix used in AWS resource names."
  type        = string
}

variable "environment" {
  description = "Deployment environment name."
  type        = string
}

variable "cluster_name" {
  description = "EKS cluster name to grant the deployment role access to."
  type        = string
}

variable "cluster_arn" {
  description = "EKS cluster ARN to allow the agent to describe."
  type        = string
}

variable "ecr_repository_arns" {
  description = "ECR repositories where Jenkins may publish application images."
  type        = list(string)
}

variable "tags" {
  description = "Tags applied to IAM resources."
  type        = map(string)
  default     = {}
}
