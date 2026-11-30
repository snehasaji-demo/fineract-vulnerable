FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /fineract
COPY . .

RUN sed -i 's/\r$//' gradlew && chmod +x gradlew \
 && ./gradlew --no-daemon -q \
      -x rat -x compileTestJava -x test -x spotlessJavaCheck -x spotlessJava \
      -Pspotless.skip=true \
      --init-script gradle/init.d/fix-okhttp-digest.gradle \
      :fineract-provider:bootJar

# =========================================

FROM eclipse-temurin:17-jre-jammy

RUN (sed -i 's#http://#https://#g' /etc/apt/sources.list.d/*.sources /etc/apt/sources.list 2>/dev/null || true) && apt-get update && apt-get upgrade -y --no-install-recommends && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=builder /fineract/fineract-provider/build/libs/fineract-provider-*.jar /app/fineract-provider.jar

EXPOSE 8443

ENTRYPOINT ["java", "-jar", "/app/fineract-provider.jar"]