#!/bin/bash
set -e

psql -v mails_user=$MAILS_USER \
     -v mails_password=$MAILS_PASSWORD \
     -v ON_ERROR_STOP=1 \
     --username "$POSTGRES_USER" \
     --dbname "$POSTGRES_DB" \
     <<-EOSQL
    CREATE USER :mails_user WITH PASSWORD :'mails_password';
    CREATE DATABASE mails;
    GRANT ALL PRIVILEGES ON DATABASE mails TO :mails_user;
EOSQL
