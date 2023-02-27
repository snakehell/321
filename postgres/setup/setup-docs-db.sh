#!/bin/bash
set -e

psql -v docs_user=$DOCS_USER \
     -v docs_password=$DOCS_PASSWORD \
     -v ON_ERROR_STOP=1 \
     --username "$POSTGRES_USER" \
     --dbname "$POSTGRES_DB" \
     <<-EOSQL
    CREATE USER :docs_user WITH PASSWORD :'docs_password';
    CREATE DATABASE docs;
    GRANT ALL PRIVILEGES ON DATABASE docs TO :docs_user;
EOSQL
