flyway \
  -url="$DB_URL" \
  -user="$DB_USER" \
  -password="$DB_PASS" \
  -locations=filesystem:./db/migration \
  migrate