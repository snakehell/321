#!/bin/bash

set -e

readonly POLL_INTERVAL=5
while ping -c 1 keycloak-setup 1>/dev/null; do
  echo "Waiting some time (${POLL_INTERVAL} sec) for Keycloak setup..."
  sleep ${POLL_INTERVAL}
done

echo "Keycloak setup is down"

if [[ -e /app/app.jar ]]; then
  echo "Running application with production profile (because app.jar file is exists)"
  echo "------------------------------------------"

  java ${WEB_JVM_PARAMS} -XX:+ExitOnOutOfMemoryError -jar /app/app.jar
else
  echo "Running application with development profile (because app.jar file is not exists)"
  echo "------------------------------------------"

  if [[ -z "$APPLICATION_ENTRY_POINT" ]]; then
    >&2 echo "Error: environment variable 'APPLICATION_ENTRY_POINT' is not set."
    >&2 echo "Solution: you should set full name of your entry-point class as value of this parameter (like 'com.demo.app.Application')"
    exit
  fi

  java -cp app:/app/lib/* -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:8787 "$APPLICATION_ENTRY_POINT"
fi
