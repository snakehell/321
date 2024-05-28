FROM openjdk:11.0.4-jdk-slim-buster

# Prepare container from `root` user
USER root

RUN apt-get update && \
    apt-get -y install unzip

# Add `spring` group and `spring` user
RUN groupadd spring \
    && useradd -g spring spring

# Add and prepare logs folder
RUN mkdir /app \
    && chown spring:spring /app \
    && mkdir /app/log \
    && chown spring:spring /app/log

# Copy application file
COPY --chown=spring:spring target/super-integration-1.0-SNAPSHOT.jar /app.jar

# Add lukoil certificates
WORKDIR /certificates_setup

COPY --chown=spring:spring cert.zip .
RUN unzip cert.zip -d certificates && \
    rm cert.zip

COPY --chown=spring:spring add-lukoil-certificates-to-cacerts.sh .
RUN chmod +x add-lukoil-certificates-to-cacerts.sh

RUN ./add-lukoil-certificates-to-cacerts.sh

# Use `spring` user instead of `root`
USER spring:spring

WORKDIR /

# Run application
CMD java $INTEGRATION_JVM_PARAMS -XX:+ExitOnOutOfMemoryError -jar /app.jar
