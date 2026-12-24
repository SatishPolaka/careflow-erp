locals {
  name_prefix = "${var.project_name}-${var.environment}-jenkins"
}

data "aws_ssm_parameter" "amazon_linux_2023" {
  name = "/aws/service/ami-amazon-linux-latest/al2023-ami-kernel-default-x86_64"
}

data "aws_iam_policy_document" "controller_assume_role" {
  statement {
    actions = ["sts:AssumeRole"]

    principals {
      type        = "Service"
      identifiers = ["ec2.amazonaws.com"]
    }
  }
}

resource "aws_iam_role" "controller" {
  name               = "${local.name_prefix}-controller"
  assume_role_policy = data.aws_iam_policy_document.controller_assume_role.json

  tags = var.tags
}

resource "aws_iam_role_policy_attachment" "controller_ssm" {
  role       = aws_iam_role.controller.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonSSMManagedInstanceCore"
}

resource "aws_iam_instance_profile" "controller" {
  name = aws_iam_role.controller.name
  role = aws_iam_role.controller.name

  tags = var.tags
}

resource "aws_security_group" "controller" {
  name        = "${local.name_prefix}-controller"
  description = "Jenkins controller accepts HTTP only from its private build agent."
  vpc_id      = var.vpc_id

  ingress {
    description     = "Jenkins agent WebSocket connection."
    from_port       = 8080
    to_port         = 8080
    protocol        = "tcp"
    security_groups = [var.jenkins_agent_security_group_id]
  }

  egress {
    description = "Allow updates and AWS Systems Manager through the private subnet NAT gateway."
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = merge(var.tags, {
    Name = "${local.name_prefix}-controller"
  })
}

resource "aws_instance" "controller" {
  ami                         = data.aws_ssm_parameter.amazon_linux_2023.value
  instance_type               = var.controller_instance_type
  subnet_id                   = var.private_subnet_ids[0]
  vpc_security_group_ids      = [aws_security_group.controller.id]
  iam_instance_profile        = aws_iam_instance_profile.controller.name
  associate_public_ip_address = false
  user_data                   = file("${path.module}/controller-user-data.sh")

  metadata_options {
    http_endpoint               = "enabled"
    http_tokens                 = "required"
    http_put_response_hop_limit = 1
  }

  root_block_device {
    volume_type           = "gp3"
    volume_size           = var.controller_root_volume_size
    encrypted             = true
    delete_on_termination = true
  }

  tags = merge(var.tags, {
    Name = "${local.name_prefix}-controller"
    Role = "jenkins-controller"
  })

  depends_on = [
    aws_iam_role_policy_attachment.controller_ssm
  ]
}

resource "aws_instance" "agent" {
  ami                         = data.aws_ssm_parameter.amazon_linux_2023.value
  instance_type               = var.agent_instance_type
  subnet_id                   = var.private_subnet_ids[0]
  vpc_security_group_ids      = [var.jenkins_agent_security_group_id]
  iam_instance_profile        = var.jenkins_agent_instance_profile
  associate_public_ip_address = false
  user_data                   = file("${path.module}/agent-user-data.sh")

  metadata_options {
    http_endpoint               = "enabled"
    http_tokens                 = "required"
    http_put_response_hop_limit = 1
  }

  root_block_device {
    volume_type           = "gp3"
    volume_size           = var.agent_root_volume_size
    encrypted             = true
    delete_on_termination = true
  }

  tags = merge(var.tags, {
    Name = "${local.name_prefix}-agent"
    Role = "jenkins-agent"
  })
}
