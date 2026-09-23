variable "region" {
  type    = string
  default = "ap-northeast-2"
}

variable "project" {
  description = "리소스 이름 prefix 및 Project 태그 값"
  type        = string
  default     = "kyungmin"
}

variable "instance_type" {
  description = "프리티어 범위 유지 (t2.micro / t3.micro)"
  type        = string
  default     = "t3.micro"
}

variable "key_name" {
  description = "(선택) 비상 SSH 접속용 키페어 이름. 기본은 SSM만 사용."
  type        = string
  default     = null
}

variable "route53_zone_id" {
  description = "(선택) 도메인 연결 시 Route53 hosted zone ID"
  type        = string
  default     = null
}

variable "backend_dns_record_name" {
  description = "(선택) 예: api.kyungmin.example.com. 지정하면 A레코드를 생성한다."
  type        = string
  default     = null
}
