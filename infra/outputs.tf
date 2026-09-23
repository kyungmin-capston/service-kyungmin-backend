# frontend infra가 terraform_remote_state로 참조하는 값들이므로 이름을 바꾸지 말 것.
output "host_instance_id" {
  description = "GitHub Actions 변수 HOST_INSTANCE_ID로 등록할 값"
  value       = module.host.instance_id
}

output "host_public_ip" {
  value = module.host.public_ip
}

output "host_security_group_id" {
  value = module.host.security_group_id
}

output "backend_ecr_repository_url" {
  value = module.backend_service.ecr_repository_url
}
