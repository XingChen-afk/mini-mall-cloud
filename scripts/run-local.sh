#!/usr/bin/env bash
# 一键打包并依次启动所有后端服务（单机直连模式，不依赖 Nacos）。
# 用法：bash scripts/run-local.sh
set -euo pipefail

cd "$(dirname "$0")/.."

echo "==> 打包（跳过测试以加快启动）"
mvn -q -B -DskipTests clean package

services=(mall-user mall-product mall-cart mall-order mall-gateway)
mkdir -p logs

for svc in "${services[@]}"; do
  echo "==> 启动 ${svc}"
  nohup java -jar "${svc}/target/${svc}.jar" > "logs/${svc}.log" 2>&1 &
  echo "$!" > "logs/${svc}.pid"
  sleep 3
done

echo "==> 全部启动完成，日志在 logs/ 下。网关：http://localhost:8080"
echo "停止：kill \$(cat logs/*.pid)"
