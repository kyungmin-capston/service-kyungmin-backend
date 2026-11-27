#!/usr/bin/env bash
# OpenStack VM 한 대 위에서 blue/green 컨테이너를 바꿔 끼우는 무중단 배포 스크립트.
# GitHub Actions(CI 서버의 self-hosted runner)가 이미지를 docker load 한 뒤 SSH로 이 스크립트를 실행한다.
#   ssh <host> "sudo bash -s -- <args>" < deploy/deploy.sh
#
# usage: deploy.sh <service> <image> <blue_port> <green_port> <container_port> [health_path]
#
# - /opt/app/<service>/.env 가 있으면 컨테이너에 --env-file로 넘긴다 (DB 접속정보 등 런타임 설정).
# - 외부 트래픽은 Cloudflare Tunnel(CI 서버) -> 이 VM의 nginx:80 -> 활성 색상 컨테이너 순으로 들어온다.
#   TLS는 Cloudflare에서 끝나므로 VM에는 인증서가 필요 없다.
# - HEALTH_RETRIES(기본 60회, 2초 간격)로 헬스체크 대기 시간을 조정할 수 있다.
set -euo pipefail

SERVICE=$1
IMAGE=$2
BLUE_PORT=$3
GREEN_PORT=$4
CONTAINER_PORT=$5
HEALTH_PATH=${6:-/}

APP_DIR="/opt/app/${SERVICE}"
STATE_FILE="${APP_DIR}/active_color"
ENV_FILE="${APP_DIR}/.env"
HEALTH_RETRIES=${HEALTH_RETRIES:-60}
NGINX_CONF="/etc/nginx/conf.d/${SERVICE}.conf"

mkdir -p "${APP_DIR}"

CURRENT_COLOR="blue"
if [[ -f "${STATE_FILE}" ]]; then
  CURRENT_COLOR=$(cat "${STATE_FILE}")
fi

if [[ "${CURRENT_COLOR}" == "blue" ]]; then
  NEW_COLOR="green"
  NEW_PORT="${GREEN_PORT}"
else
  NEW_COLOR="blue"
  NEW_PORT="${BLUE_PORT}"
fi

echo "[deploy] ${SERVICE}: ${CURRENT_COLOR} -> ${NEW_COLOR} (port ${NEW_PORT}, image ${IMAGE})"

# 1) 새 색상 컨테이너 기동 (기존 컨테이너는 건드리지 않음 -> 무중단)
ENV_ARGUMENTS=()
if [[ -f "${ENV_FILE}" ]]; then
  ENV_ARGUMENTS=(--env-file "${ENV_FILE}")
fi

docker rm -f "${SERVICE}-${NEW_COLOR}" >/dev/null 2>&1 || true
docker run -d --name "${SERVICE}-${NEW_COLOR}" --restart unless-stopped \
  -p "127.0.0.1:${NEW_PORT}:${CONTAINER_PORT}" \
  "${ENV_ARGUMENTS[@]}" \
  "${IMAGE}"

# 2) 헬스체크: 실패하면 새 컨테이너만 정리하고 종료 (기존 컨테이너가 계속 트래픽을 받으므로 안전)
HEALTHY="false"
for attempt in $(seq 1 "${HEALTH_RETRIES}"); do
  if curl -fs "http://127.0.0.1:${NEW_PORT}${HEALTH_PATH}" >/dev/null; then
    HEALTHY="true"
    break
  fi
  sleep 2
done

if [[ "${HEALTHY}" != "true" ]]; then
  echo "[deploy] health check FAILED, removing new container"
  docker logs "${SERVICE}-${NEW_COLOR}" --tail 80 || true
  docker rm -f "${SERVICE}-${NEW_COLOR}" >/dev/null 2>&1 || true
  exit 1
fi
echo "[deploy] health check passed"

# 3) nginx가 새 포트를 바라보도록 바꾸고 graceful reload (연결 끊김 없음)
# Tunnel이 어떤 Host 헤더로 들어와도 받도록 default_server로 두고, 우분투 기본 사이트는 끈다.
# Cloudflare가 넘겨준 X-Forwarded-Proto(https)를 그대로 전달해야 Spring이 https 기준으로 URL을 만든다.
rm -f /etc/nginx/sites-enabled/default

cat > "${NGINX_CONF}" <<EOF
map \$http_x_forwarded_proto \$${SERVICE}_forwarded_proto {
    default \$http_x_forwarded_proto;
    ""      \$scheme;
}

server {
    listen 80 default_server;
    listen [::]:80 default_server;
    server_name _;

    client_max_body_size 20m;

    location / {
        proxy_pass http://127.0.0.1:${NEW_PORT};
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto \$${SERVICE}_forwarded_proto;
    }
}
EOF

nginx -t
systemctl reload nginx

# 4) 커넥션 drain 대기 후 이전 색상 컨테이너 종료
sleep 5
docker stop "${SERVICE}-${CURRENT_COLOR}" >/dev/null 2>&1 || true
docker rm "${SERVICE}-${CURRENT_COLOR}" >/dev/null 2>&1 || true

echo "${NEW_COLOR}" > "${STATE_FILE}"

# 5) 디스크 정리: 이 서비스 이미지 중 실행 중인 컨테이너가 쓰지 않는 것은 지운다
docker image prune -af --filter "label=app=${SERVICE}" >/dev/null || true

echo "[deploy] done, active=${NEW_COLOR}"
