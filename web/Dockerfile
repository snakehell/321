FROM openjdk:11.0.4-jdk-slim-buster

USER root

RUN groupadd spring
RUN useradd -g spring spring

RUN apt-get update && \
    apt-get -y install iputils-ping && \
    apt-get -y install unzip

WORKDIR /

# Add and prepare application folder
RUN mkdir app
RUN chown spring:spring app

COPY --chown=spring:spring wait-for-keycloak-setup-and-run.sh .
RUN chmod u+x wait-for-keycloak-setup-and-run.sh

COPY --chown=spring:spring extract-and-remove-jar-if-dev-environment.sh app/
RUN chmod u+x app/extract-and-remove-jar-if-dev-environment.sh

ARG JAR_FILE=target/*.jar
COPY --chown=spring:spring ${JAR_FILE} app/app.jar

RUN mkdir app/log && chown spring:spring app/log

# Add lukoil certificates
USER spring:spring

WORKDIR /certificates_setup

COPY --chown=spring:spring cert.zip .
RUN unzip cert.zip -d certificates && \
    rm cert.zip

COPY --chown=spring:spring add-lukoil-certificates-to-cacerts.sh .
RUN chmod +x add-lukoil-certificates-to-cacerts.sh

USER root
RUN ./add-lukoil-certificates-to-cacerts.sh

USER spring:spring

WORKDIR /

ARG BUILD_PROFILE
RUN app/extract-and-remove-jar-if-dev-environment.sh
RUN rm app/extract-and-remove-jar-if-dev-environment.sh

CMD /wait-for-keycloak-setup-and-run.sh
