#!/bin/bash
set -e

psql -v super_user=$SUPER_USER \
     -v super_password=$SUPER_PASSWORD \
     -v ON_ERROR_STOP=1 \
     --username "$POSTGRES_USER" \
     --dbname "$POSTGRES_DB" \
     <<-EOSQL
    CREATE USER :super_user WITH PASSWORD :'super_password';
    CREATE DATABASE super;
    GRANT ALL PRIVILEGES ON DATABASE super TO :super_user;
EOSQL
