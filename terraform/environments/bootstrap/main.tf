locals {
  common_tags = merge(var.tags, {
    Project   = "careflow"
    ManagedBy = "Terraform"
    Purpose   = "Terraform state storage"
  })
}

module "s3_backend" {
  source = "../../modules/s3_backend"

  bucket_prefix = var.bucket_prefix
  aws_region    = var.aws_region
  tags          = local.common_tags
}
