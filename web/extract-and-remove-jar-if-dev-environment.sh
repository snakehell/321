#!/bin/bash

if [[ $BUILD_PROFILE == 'dev' ]]; then
  echo "Development profile: extract and remove app.jar" \
  && mkdir -p /app/tmp \
  && cd /app/tmp \
  && jar -xf /app/app.jar \
  && mv BOOT-INF/lib /app \
  && mv META-INF /app \
  && mv BOOT-INF/classes/* /app \
  && cd /app \
  && rm -rf tmp app.jar
fi
