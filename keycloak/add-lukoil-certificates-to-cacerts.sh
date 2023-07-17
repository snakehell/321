for cert in certificates/*; do
  keytool -import -alias "$cert" -cacerts -file "$cert" -storepass changeit -noprompt
done