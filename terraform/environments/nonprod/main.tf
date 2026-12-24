locals {
  cluster_name = "${var.project_name}-${var.environment}-eks"
  common_tags = merge(var.tags, {
    Project     = var.project_name
    Environment = var.environment
    ManagedBy   = "Terraform"
  })

  application_services = toset([
    "auth-service",
    "customer-service",
    "product-service",
    "order-service",
    "inventory-service",
    "purchasing-service",
    "billing-service",
    "pricing-service",
    "contract-service",
    "api-gateway",
    "careflow-frontend"
  ])
}

module "vpc" {
  source = "../../modules/vpc"

  project_name            = var.project_name
  environment             = var.environment
  cluster_name            = local.cluster_name
  vpc_cidr                = var.vpc_cidr
  availability_zone_count = var.availability_zone_count
  tags                    = local.common_tags
}

module "eks" {
  source = "../../modules/eks"

  project_name        = var.project_name
  environment         = var.environment
  kubernetes_version  = var.kubernetes_version
  private_subnet_ids  = module.vpc.private_subnet_ids
  cluster_admin_cidrs = var.cluster_admin_cidrs
  node_instance_types = var.node_instance_types
  node_min_size       = var.node_min_size
  node_desired_size   = var.node_desired_size
  node_max_size       = var.node_max_size
  tags                = local.common_tags
}

module "rds" {
  source = "../../modules/rds"

  project_name                   = var.project_name
  environment                    = var.environment
  vpc_id                         = module.vpc.vpc_id
  private_subnet_ids             = module.vpc.private_subnet_ids
  private_subnet_cidrs           = module.vpc.private_subnet_cidrs
  database_name                  = var.database_name
  database_username              = var.database_username
  database_instance_class        = var.database_instance_class
  database_allocated_storage     = var.database_allocated_storage
  database_max_allocated_storage = var.database_max_allocated_storage
  database_multi_az              = var.database_multi_az
  database_skip_final_snapshot   = var.database_skip_final_snapshot
  tags                           = local.common_tags
}

module "ecr" {
  source = "../../modules/ecr"

  project_name  = var.project_name
  environment   = var.environment
  service_names = local.application_services
  tags          = local.common_tags
}

module "jenkins_agent" {
  source = "../../modules/iam_jenkins_agent"

  project_name        = var.project_name
  environment         = var.environment
  ecr_repository_arns = values(module.ecr.repository_arns)
  tags                = local.common_tags
}

module "jenkins_ec2" {
  source = "../../modules/jenkins_ec2"

  project_name                    = var.project_name
  environment                     = var.environment
  vpc_id                          = module.vpc.vpc_id
  private_subnet_ids              = module.vpc.private_subnet_ids
  jenkins_agent_security_group_id = module.vpc.jenkins_agent_security_group_id
  jenkins_agent_instance_profile  = module.jenkins_agent.instance_profile_name
  controller_instance_type        = var.jenkins_controller_instance_type
  agent_instance_type             = var.jenkins_agent_instance_type
  controller_root_volume_size     = var.jenkins_controller_root_volume_size
  agent_root_volume_size          = var.jenkins_agent_root_volume_size
  tags                            = local.common_tags

  depends_on = [module.jenkins_agent]
}

module "secrets" {
  source = "../../modules/secrets"

  project_name = var.project_name
  environment  = var.environment
  tags         = local.common_tags
}

module "external_secrets_irsa" {
  source = "../../modules/iam_irsa"

  project_name       = var.project_name
  environment        = var.environment
  oidc_issuer_url    = module.eks.oidc_issuer_url
  service_account    = "external-secrets"
  service_account_ns = "external-secrets"
  secret_arns = [
    module.rds.database_master_secret_arn,
    module.secrets.application_secret_arn
  ]
  tags = local.common_tags
}
