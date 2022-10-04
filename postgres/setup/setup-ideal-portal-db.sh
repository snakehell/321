#!/bin/bash
set -e

psql -v ideal_portal_user=$IDEAL_PORTAL_USER \
     -v ideal_portal_password=$IDEAL_PORTAL_PASSWORD \
     -v ON_ERROR_STOP=1 \
     --username "$POSTGRES_USER" \
     --dbname "$POSTGRES_DB" \
     <<-EOSQL
    CREATE USER :ideal_portal_user WITH PASSWORD :'ideal_portal_password';
    CREATE DATABASE ideal_portal;
    GRANT ALL PRIVILEGES ON DATABASE ideal_portal TO :ideal_portal_user;
EOSQL
