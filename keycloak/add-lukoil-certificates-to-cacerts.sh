for cert in certificates/*; do
  # Удалять сертификаты перед их установкой необходимо из-за того, что иногда, по какой-то причине, docker при построении image
  # пытается установить эти сертификаты еще раз вместо того, чтобы взять их из кэша, и при попытке установить их еще раз падает
  # ошибка, и сборка image прерывается. При попытке удаления несуществующих сертификатов (при 1-ом построении image) ошибка тоже
  # падает, но сборка не прерывается.
  keytool -delete -alias "$cert" -cacerts -file "$cert" -storepass changeit -noprompt
  keytool -import -alias "$cert" -cacerts -file "$cert" -storepass changeit -noprompt
done
