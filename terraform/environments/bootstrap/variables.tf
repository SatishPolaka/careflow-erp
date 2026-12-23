variable "aws_region" {
  description = "AWS region for the Terraform state bucket."
  type        = string
  default     = "ap-south-1"
}

variable "bucket_prefix" {
  description = "Globally unique lowercase prefix for the S3 state bucket."
  type        = string
  default     = "careflow-erp-tfstate"
}

variable "tags" {
  description = "Additional tags applied to the state bucket."
  type        = map(string)
  default     = {}
}
