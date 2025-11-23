FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
RUN ./mvnw dependency:go-offline

COPY src src
COPY Wallet_LaboratoryManagement wallet

RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar
COPY --from=build /app/wallet /app/wallet

ENV TNS_ADMIN=/app/wallet

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]