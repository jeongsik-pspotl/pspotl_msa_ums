#!/bin/bash
set -euo pipefail

# 프로젝트 루트 디렉토리 설정
PROJECT_ROOT=$(pwd)

echo ">>> [1/4] Docker Compose 서비스를 기동합니다..."
docker compose up -d

echo ">>> [2/4] 컨테이너 기동 상태를 확인합니다..."
docker compose ps

echo ">>> [3/4] 주요 인프라 서비스 헬스체크를 시작합니다..."

check_health() {
    local service_name=$1
    local max_attempts=12
    local attempt=1

    echo -n "명령: $service_name 헬스체크 대기 중..."
    while [ $attempt -le $max_attempts ]; do
        if docker compose ps "$service_name" --format json | grep -q '"Health":"healthy"'; then
            echo " [성공]"
            return 0
        fi
        echo -n "."
        sleep 5
        attempt=$((attempt + 1))
    done
    echo " [실패]"
    return 1
}

services=("mariadb" "redis" "rabbitmq" "kafka")
for service in "${services[@]}"; do
    check_health "$service"
done

echo ">>> [4/4] 핵심 애플리케이션 포트 응답을 확인합니다..."

check_port() {
    local port=$1
    local name=$2
    if curl -s "http://localhost:$port/actuator/health" > /dev/null; then
        echo "포트 $port ($name): UP"
    else
        echo "포트 $port ($name): DOWN (Actuator 미응답)"
    fi
}

# 애플리케이션 서비스 포트 정의
declare -A apps=(
    ["8080"]="biztalk-api"
    ["8081"]="biztalk-engine"
    ["8082"]="biztalk-webhook"
    ["8083"]="biztalk-retry"
    ["8085"]="biztalk-mockserver"
)

for port in "${!apps[@]}"; do
    check_port "$port" "${apps[$port]}"
done

echo ">>> 모든 검증이 완료되었습니다."
