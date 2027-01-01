#!/bin/sh
# DB 볼륨을 처음 만들 때 한 번만 돈다. 계정 3개와 Airflow 메타 DB를 만든다.
# 테이블별 권한은 Flyway 마이그레이션에서 준다 (테이블 설계서 8장, 상세설계서 6.4).
set -eu

psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB" <<SQL
CREATE ROLE fc_migrator LOGIN PASSWORD '${FC_MIGRATOR_PASSWORD}';
CREATE ROLE fc_api      LOGIN PASSWORD '${FC_API_PASSWORD}';
CREATE ROLE fc_batch    LOGIN PASSWORD '${FC_BATCH_PASSWORD}';

-- fc_migrator만 스키마를 소유하고 DDL을 실행한다
ALTER DATABASE ${POSTGRES_DB} OWNER TO fc_migrator;
ALTER SCHEMA public OWNER TO fc_migrator;

-- Airflow 메타데이터는 같은 인스턴스의 다른 데이터베이스에 둔다 (아키텍처 설계서 9.1)
CREATE ROLE airflow LOGIN PASSWORD '${AIRFLOW_DB_PASSWORD}';
CREATE DATABASE airflow OWNER airflow;
SQL
