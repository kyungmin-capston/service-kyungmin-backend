# 이미지 저장소 (기존 MinIO 대체). MinIO 자바 클라이언트가 S3 API 호환이라 앱 코드는 그대로 두고
# minio.endpoint / access-key / secret-key / bucket 설정만 S3 값으로 바꿔서 사용한다.
data "aws_caller_identity" "current" {}

resource "aws_s3_bucket" "images" {
  # 버킷 이름은 전역 유일해야 하므로 계정 ID를 붙인다
  bucket = "${var.project}-backend-images-${data.aws_caller_identity.current.account_id}"
}

resource "aws_s3_bucket_public_access_block" "images" {
  bucket = aws_s3_bucket.images.id

  block_public_acls       = true
  ignore_public_acls      = true
  block_public_policy     = true
  restrict_public_buckets = true
}

resource "aws_s3_bucket_server_side_encryption_configuration" "images" {
  bucket = aws_s3_bucket.images.id

  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}

# 앱 전용 IAM 사용자. presigned URL(최대 7일)은 서명한 자격증명이 살아있는 동안만 유효하므로
# 몇 시간 뒤 만료되는 인스턴스 역할 대신 고정 액세스 키를 쓴다.
resource "aws_iam_user" "backend_app" {
  name = "${var.project}-backend-app"
}

resource "aws_iam_user_policy" "backend_app_s3" {
  name = "s3-images"
  user = aws_iam_user.backend_app.name

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect   = "Allow"
        Action   = ["s3:ListBucket", "s3:GetBucketLocation"]
        Resource = aws_s3_bucket.images.arn
      },
      {
        Effect   = "Allow"
        Action   = ["s3:GetObject", "s3:PutObject", "s3:DeleteObject"]
        Resource = "${aws_s3_bucket.images.arn}/*"
      },
    ]
  })
}

resource "aws_iam_access_key" "backend_app" {
  user = aws_iam_user.backend_app.name
}
