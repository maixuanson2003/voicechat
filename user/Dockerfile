FROM maven:3.9.8-eclipse-temurin-21

WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY . .



EXPOSE 4001

# Lệnh chạy ứng dụng
CMD ["mvn", "spring-boot:run"]