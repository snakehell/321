#!/bin/bash
set -e

psql -v keycloak_user=$KEYCLOAK_USER \
     -v keycloak_password=$KEYCLOAK_PASSWORD \
     -v ON_ERROR_STOP=1 \
     --username "$POSTGRES_USER" \
     --dbname "$POSTGRES_DB" \
     <<-EOSQL
    CREATE USER :keycloak_user WITH PASSWORD :'keycloak_password';
    CREATE DATABASE keycloak;
    GRANT ALL PRIVILEGES ON DATABASE keycloak TO :keycloak_user;
EOSQL
