-- MySQL Exporter 사용자 생성 스크립트
-- Prometheus MySQL Exporter가 메트릭을 수집할 수 있도록 권한 부여

CREATE USER IF NOT EXISTS 'exporter'@'%' IDENTIFIED BY 'exporter_password';
GRANT PROCESS, REPLICATION CLIENT, SELECT ON *.* TO 'exporter'@'%';
FLUSH PRIVILEGES;
