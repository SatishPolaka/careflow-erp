variable "bucket_prefix" {
  description = "Globally unique lowercase prefix for the S3 state bucket."
  type        = string

  validation {
    condition     = can(regex("^[a-z0-9][a-z0-9-]{1,30}[a-z0-9]$", var.bucket_prefix))
    error_message = "bucket_prefix must be 3-32 lowercase letters, digits, or hyphens and start and end with a letter or digit."
  }
}

variable "aws_region" {
  description = "AWS region containing the state bucket."
  type        = string
}

variable "tags" {
  description = "Tags applied to the state bucket."
  type        = map(string)
  default     = {}
}
