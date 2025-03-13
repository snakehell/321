#!/usr/bin/env bash

die() {
  echo >&2 "$@"
  exit 1
}

export PATH=${PATH}:/opt/keycloak/bin

readonly POLL_INTERVAL=5
while [[ "$(curl -s -o /dev/null -w ''%{http_code}'' ${KEYCLOAK_BACKEND_URL})" -ne "303" ]]; do
  echo "Waiting some time (${POLL_INTERVAL} sec) for Keycloak startup..."
  sleep ${POLL_INTERVAL}
done

kcadm.sh config credentials \
  --server ${KEYCLOAK_BACKEND_URL} \
  --realm master \
  --user ${KEYCLOAK_MASTER_USER} \
  --password ${KEYCLOAK_MASTER_PASSWORD} || die "Cannot login to Keycloak"

readonly KEYCLOAK_SUPER_REALM_ID=$(kcadm.sh get realms/${KEYCLOAK_SUPER_REALM} --fields id --format csv --noquotes)
if [[ -n ${KEYCLOAK_SUPER_REALM_ID} ]]; then
  echo "Realm ${KEYCLOAK_SUPER_REALM} already exists. Skip setup realm, roles and users."
else
  kcadm.sh create realms \
    -s realm=${KEYCLOAK_SUPER_REALM} \
    -s enabled=true \
    -s loginTheme=iDEAL \
    -s internationalizationEnabled=true \
    -s "supportedLocales=[\"ru\"]" \
    -s defaultLocale=ru

  kcadm.sh create roles -r ${KEYCLOAK_SUPER_REALM} -s name=Admin
  kcadm.sh create roles -r ${KEYCLOAK_SUPER_REALM} -s name=Authenticated

  kcadm.sh update realms/${KEYCLOAK_SUPER_REALM} -s 'defaultRoles=["offline_access", "uma_authorization",
  "Authenticated"]'

  readonly KEYCLOAK_SUPER_USER_TEMPORARY_PASSWORD=pa55w0rd

  kcadm.sh create users -r ${KEYCLOAK_SUPER_REALM} -s username=${KEYCLOAK_SUPER_USER} -s enabled=true
  kcadm.sh set-password -r ${KEYCLOAK_SUPER_REALM} --username ${KEYCLOAK_SUPER_USER} --new-password ${KEYCLOAK_SUPER_USER_TEMPORARY_PASSWORD} --temporary
  kcadm.sh add-roles --uusername ${KEYCLOAK_SUPER_USER} --rolename Admin --rolename Authenticated -r ${KEYCLOAK_SUPER_REALM}
fi

readonly KEYCLOAK_SUPER_WEB_ID=$(kcadm.sh get realms/${KEYCLOAK_SUPER_REALM}/clients --fields id --format csv --noquotes --query clientId=${KEYCLOAK_SUPER_WEB_CLIENT_ID})
if [[ -n ${KEYCLOAK_SUPER_WEB_ID} ]]; then
  echo "Client ${KEYCLOAK_SUPER_WEB_CLIENT_ID} already exists. Skip setup client."
else
  kcadm.sh create clients \
    -r ${KEYCLOAK_SUPER_REALM} \
    -s clientId=${KEYCLOAK_SUPER_WEB_CLIENT_ID} \
    -s enabled=true \
    -s clientAuthenticatorType=client-secret \
    -s secret=${KEYCLOAK_SUPER_WEB_SECRET} \
    -s "redirectUris=[\"/super/*\"]"
fi

# Logout
rm ~/.keycloak/kcadm.config
