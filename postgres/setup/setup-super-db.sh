#!/bin/bash
set -e

psql -v super_user=$SUPER_USER \
     -v super_password=$SUPER_PASSWORD \
     -v alpha_user='alpha' \
     -v alpha_password='pa55w0rd' \
     -v ON_ERROR_STOP=1 \
     --username "$POSTGRES_USER" \
     --dbname "$POSTGRES_DB" \
     <<-EOSQL
    CREATE USER :super_user WITH PASSWORD :'super_password';
    CREATE USER :alpha_user WITH PASSWORD :'alpha_password';
    CREATE DATABASE super;
    GRANT ALL PRIVILEGES ON DATABASE super TO :super_user;
EOSQL
