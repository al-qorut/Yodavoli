# Tahap 1: Build aplikasi menggunakan JDK 17 (Kompatibel dengan AGP 9 & Gradle 9)
FROM azul/zulu-openjdk:21-latest AS build
WORKDIR /app

# Salin file Gradle wrapper & konfigurasi terlebih dahulu untuk efisiensi cache Docker
COPY gradlew .
COPY gradle gradle
COPY build.gradle.kts .
COPY settings.gradle.kts .
COPY gradle/libs.versions.toml gradle/

# Beri izin eksekusi wrapper
RUN chmod +x ./gradlew
#RUN chmod +x gradlew

# Salin source code seluruh modul
COPY . .
#COPY server server

# Bangun Fat JAR khusus modul :server tanpa menjalankan test yang tidak perlu di tahap build container
RUN ./gradlew :server:buildFatJar --no-daemon -x test

# Tahap 2: Runtime image JRE 17 yang ringan & cepat
FROM azul/zulu-openjdk:21-jre-headless
WORKDIR /app

# Informasi Port yang digunakan Ktor
EXPOSE 8080

# Salin file Fat JAR dari stage build
COPY --from=build /app/server/build/libs/*-all.jar app.jar

EXPOSE 8080
# Jalankan aplikasi dengan alokasi RAM aman (380MB) untuk Render Free Tier (512MB)
ENTRYPOINT ["java", "-Xmx380m", "-jar", "app.jar"]