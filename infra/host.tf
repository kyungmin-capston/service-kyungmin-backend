# backend 전용 EC2 호스트. frontend는 별도 인스턴스(service-kyungmin-frontend/infra)로 분리되어 있다.
module "host" {
  source = "git::https://github.com/kyungmin-capston/module-terrashell.git//modules/host?ref=v1.2.0"

  name          = var.project
  instance_type = var.instance_type
  key_name      = var.key_name

  tags = local.tags
}
