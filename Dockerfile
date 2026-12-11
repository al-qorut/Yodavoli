# Tahap 1: Build aplikasi menggunakan Azul Zulu JDK 21
FROM azul/zulu-openjdk:21-latest AS build
WORKDIR /app

# Salin seluruh source code proyek KMP
COPY . .

# Bersihkan line-ending Windows (CRLF) jika ada dan beri izin eksekusi pada gradlew
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

# Bangun Fat JAR khusus modul :server tanpa menjalankan test
RUN ./gradlew :server:buildFatJar --no-daemon -x test

# Tahap 2: Runtime image JRE 21 yang ringan
FROM azul/zulu-openjdk:21-jre-headless
WORKDIR /app

# Informasi Port yang digunakan Ktor
EXPOSE 8080

# Salin file Fat JAR dari stage build
COPY --from=build /app/server/build/libs/*-all.jar app.jar

# Jalankan aplikasi dengan alokasi RAM aman
ENTRYPOINT ["java", "-Xmx380m", "-jar", "app.jar"]
