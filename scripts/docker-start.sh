#!/usr/bin/env bash
set -euo pipefail

export SPRING_DATASOURCE_PASSWORD="${SPRING_DATASOURCE_PASSWORD:-root}"
export MYSQL_ROOT_PASSWORD="${MYSQL_ROOT_PASSWORD:-$SPRING_DATASOURCE_PASSWORD}"
export MYSQL_DATABASE="${MYSQL_DATABASE:-pharmacy}"

mkdir -p /docker-entrypoint-initdb.d
cp /app/db/init.sql /docker-entrypoint-initdb.d/01-init.sql

docker-entrypoint.sh mysqld --bind-address=127.0.0.1 --port=3306 &
MYSQL_PID=$!

for _ in $(seq 1 60); do
    if mysqladmin ping -h127.0.0.1 -uroot -p"${MYSQL_ROOT_PASSWORD}" --silent >/dev/null 2>&1; then
        break
    fi
    sleep 1
done

java -jar /app/app.jar > /var/log/pharmacy-backend.log 2>&1 &
JAVA_PID=$!

for _ in $(seq 1 90); do
    if (echo > /dev/tcp/127.0.0.1/8080) >/dev/null 2>&1; then
        break
    fi
    sleep 1
done

tail -n 40 /var/log/pharmacy-backend.log || true

echo "Pharmacy system started"
echo "Frontend: http://0.0.0.0:8080"
echo "Backend API: http://0.0.0.0:8080/api"
echo "MySQL: 127.0.0.1:3306"

while kill -0 "${MYSQL_PID}" >/dev/null 2>&1 && kill -0 "${JAVA_PID}" >/dev/null 2>&1; do
    sleep 5
done

echo "A required process exited"
exit 1
