#!/bin/sh

set -e

echo "Setup credentials for accessing /logs..."
htpasswd -bc /etc/nginx/.logs-htpasswd "${NGINX_LOGS_USER}" "${NGINX_LOGS_PASSWORD}"
echo "Setup credentials complete. Start nginx app"

exec "$@"
