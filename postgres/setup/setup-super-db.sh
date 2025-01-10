#!/bin/bash
set -e

psql -v super_user=$SUPER_USER \
     -v super_password=$SUPER_PASSWORD \
     -v support_user='support' \
     -v support_password='pa55w0rd' \
     -v alpha_user='alpha' \
     -v alpha_password='pa55w0rd' \
     -v powerbi_user='powerbi' \
     -v powerbi_password='pa55w0rd' \
     -v esb_user='esb' \
     -v esb_password='pa55w0rd' \
     -v ON_ERROR_STOP=1 \
     --username "$POSTGRES_USER" \
     --dbname "$POSTGRES_DB" \
     <<-EOSQL
    CREATE USER :super_user WITH PASSWORD :'super_password';
    CREATE USER :support_user WITH PASSWORD :'support_password';
    CREATE USER :alpha_user WITH PASSWORD :'alpha_password';
    CREATE USER :powerbi_user WITH PASSWORD :'powerbi_password';
    CREATE USER :esb_user WITH PASSWORD :'esb_password';

    CREATE DATABASE super;
    GRANT ALL PRIVILEGES ON DATABASE super TO :super_user;
EOSQL
