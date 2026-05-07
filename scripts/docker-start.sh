#!/usr/bin/env bash
set -euo pipefail

export SPRING_DATASOURCE_PASSWORD="${SPRING_DATASOURCE_PASSWORD:-root}"

mkdir -p /run/mysqld /var/log/nginx
chown -R mysql:mysql /run/mysqld /var/lib/mysql

if [ ! -d /var/lib/mysql/mysql ]; then
    mysqld --initialize-insecure --user=mysql --datadir=/var/lib/mysql
fi

mysqld_safe --datadir=/var/lib/mysql --bind-address=127.0.0.1 --socket=/run/mysqld/mysqld.sock &

for _ in $(seq 1 60); do
    if mysqladmin ping --protocol=socket -uroot --silent >/dev/null 2>&1 || \
       mysqladmin ping -h127.0.0.1 -uroot -proot --silent >/dev/null 2>&1; then
        break
    fi
    sleep 1
done

mysql --protocol=socket -uroot <<'SQL' >/dev/null 2>&1 || true
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'root';
FLUSH PRIVILEGES;
SQL

mysql -h127.0.0.1 -uroot -proot <<'SQL'
CREATE DATABASE IF NOT EXISTS pharmacy DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
SQL

if [ ! -f /var/lib/mysql/.pharmacy_seeded ]; then
    mysql -h127.0.0.1 -uroot -proot pharmacy < /app/db/init.sql
    touch /var/lib/mysql/.pharmacy_seeded
fi

java -jar /app/app.jar > /var/log/pharmacy-backend.log 2>&1 &

for _ in $(seq 1 90); do
    if nc -z 127.0.0.1 8080; then
        break
    fi
    sleep 1
done

tail -n 40 /var/log/pharmacy-backend.log || true

echo "Pharmacy system started"
echo "Frontend: http://0.0.0.0:80"
echo "Backend API: http://0.0.0.0:8080/api"
echo "MySQL: 127.0.0.1:3306"

exec nginx -g "daemon off;"
