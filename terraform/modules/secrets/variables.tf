variable "project_name" {
  description = "Lowercase project prefix used in secret names."
  type        = string
}

variable "environment" {
  description = "Deployment environment used in secret names."
  type        = string
}

variable "tags" {
  description = "Tags applied to Secrets Manager resources."
  type        = map(string)
  default     = {}
}
