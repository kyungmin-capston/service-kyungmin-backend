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

output "images_bucket_name" {
  value = aws_s3_bucket.images.bucket
}

output "backend_app_access_key_id" {
  value = aws_iam_access_key.backend_app.id
}

# 확인: terraform output -raw backend_app_secret_access_key
output "backend_app_secret_access_key" {
  value     = aws_iam_access_key.backend_app.secret
  sensitive = true
}
