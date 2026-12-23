terraform {
  required_version = ">= 1.6.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
    random = {
      source  = "hashicorp/random"
      version = "~> 3.6"
    }
  }
}

provider "aws" {
  region = var.aws_region
}

variable "aws_region" {
  type    = string
  default = "ap-south-1"
}

variable "env_name" {
  type = string
}

resource "random_pet" "stack" {
  prefix = var.env_name
  length = 2
}

output "stack_id" {
  value = random_pet.stack.id
}
