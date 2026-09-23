# 공유 EC2 호스트. 전체 프로젝트에서 이 리포지토리만 소유/생성한다.
# frontend 등 다른 서비스는 이 state를 terraform_remote_state로 참조해 같은 호스트에 얹힌다.
module "host" {
  source = "git::https://github.com/kyungmin-capston/module-terrashell.git//modules/host?ref=v1.0.1"

  name          = var.project
  instance_type = var.instance_type
  key_name      = var.key_name

  tags = local.tags
}
