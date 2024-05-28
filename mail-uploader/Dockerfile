FROM openjdk:11.0.16-jdk-slim-buster

# Prepare container from `root` user
USER root

# Add `spring` group and `spring` user
RUN groupadd spring \
    && useradd -g spring spring

# Add and prepare logs folder
RUN mkdir /app \
    && chown spring:spring /app \
    && mkdir /app/log \
    && chown spring:spring /app/log

# Copy application file
COPY --chown=spring:spring target/super-mail-uploader-1.0-SNAPSHOT.jar /app.jar

# Use `spring` user instead of `root`
USER spring:spring

# Run application
CMD java $MAIL_UPLOADER_JVM_PARAMS -XX:+ExitOnOutOfMemoryError -jar /app.jar
