resource "aws_secretsmanager_secret" "application" {
  name        = "${var.project_name}/${var.environment}/application"
  description = "CareFlow application credentials; populate the value outside Terraform."

  tags = var.tags
}
