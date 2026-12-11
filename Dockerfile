# 1. Derleme aşaması
FROM maven:3.9.5-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# 2. Çalıştırma aşaması: JDK yerine daha hafif JRE (derlemeyle aynı Java 21)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080

# Render ücretsiz plan 512 MB: Java'nın toplam belleği ~450 MB'ı geçmesin.
#  -Xmx200m                  → nesneler (heap) en fazla 200 MB
#  -XX:MaxMetaspaceSize=170m → Spring/Hibernate sınıfları için alan
#  -XX:ReservedCodeCacheSize=40m, -XX:TieredStopAtLevel=1 → derlenmiş kod için daha az bellek
#  -XX:MaxDirectMemorySize=32m → ağ (Netty) tamponları
#  -Xss512k                  → iş parçacığı başına daha küçük yığın
#  -XX:+UseSerialGC          → en az bellek kullanan çöp toplayıcı (tek kullanıcılı küçük sunucu için ideal)
#  -XX:+ExitOnOutOfMemoryError → bellek biterse donup kalmak yerine kapanıp yeniden başlasın
ENV JAVA_TOOL_OPTIONS="-Xmx200m -Xss512k -XX:MaxMetaspaceSize=170m -XX:ReservedCodeCacheSize=40m -XX:MaxDirectMemorySize=32m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:+ExitOnOutOfMemoryError"

CMD ["java", "-jar", "app.jar"]
