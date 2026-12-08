docker run -d --name aop-online-db-local \
  -e POSTGRES_DB=aop_online \
  -e POSTGRES_USER=aop_online \
  -e POSTGRES_PASSWORD=change-me \
  -p 5432:5432 \
  postgres:16-alpine

#./gradlew bootRun
export AOP_ADMIN_USERNAME=admin
export AOP_ADMIN_PASSWORD=admin123
export AOP_DM_PASSPHRASE_HASH='$2a$10$N9qo8uLOickgx2ZMRZoMye1VdHLx/PmhBuBROV0PotgVKujtuYLSO'   # Klartext: "secret"
./gradlew --no-daemon bootRun