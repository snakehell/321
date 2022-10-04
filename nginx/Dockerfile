FROM nginx:1.22.0-alpine

ARG CONFIG_PATH=nginx.conf

RUN apk update \
    && apk add apache2-utils
COPY setup-logs-credentials-and-run.sh /

COPY ${CONFIG_PATH} /etc/nginx/nginx.conf

CMD ["/setup-logs-credentials-and-run.sh", "nginx", "-g", "daemon off;"]
