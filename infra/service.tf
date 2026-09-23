module "backend_service" {
  source = "git::https://github.com/kyungmin-capston/module-terrashell.git//modules/service?ref=v1.0.1"

  service_name = "backend"

  create_dns_record = var.backend_dns_record_name != null
  route53_zone_id   = var.route53_zone_id
  dns_record_name   = var.backend_dns_record_name
  host_public_ip    = module.host.public_ip

  tags = local.tags
}
