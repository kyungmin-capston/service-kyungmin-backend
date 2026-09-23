terraform {
  required_version = ">= 1.10.0" # S3 native locking (use_lockfile)

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = ">= 5.0"
    }
  }

  # 실제 값은 backend.hcl 참고: terraform init -backend-config=backend.hcl
  backend "s3" {}
}

provider "aws" {
  region = var.region

  default_tags {
    tags = local.tags
  }
}

locals {
  tags = {
    Project   = var.project
    ManagedBy = "terraform"
    Repo      = "service-kyungmin-backend"
  }
}
