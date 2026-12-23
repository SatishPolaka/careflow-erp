variable "project_name" {
  description = "Lowercase project prefix used in repository names."
  type        = string
}

variable "environment" {
  description = "Deployment environment name."
  type        = string
}

variable "service_names" {
  description = "Application services that need ECR repositories."
  type        = set(string)
}

variable "tags" {
  description = "Tags applied to ECR resources."
  type        = map(string)
  default     = {}
}
