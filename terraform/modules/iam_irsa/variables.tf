variable "project_name" {
  description = "Lowercase project prefix used in IAM resource names."
  type        = string
}

variable "environment" {
  description = "Deployment environment name."
  type        = string
}

variable "oidc_issuer_url" {
  description = "EKS cluster OIDC issuer URL."
  type        = string
}

variable "service_account" {
  description = "Kubernetes service account allowed to assume the role."
  type        = string
}

variable "service_account_ns" {
  description = "Namespace containing the trusted service account."
  type        = string
}

variable "secret_arns" {
  description = "Secrets Manager ARNs this role may read."
  type        = list(string)
}

variable "tags" {
  description = "Tags applied to IAM resources."
  type        = map(string)
  default     = {}
}
