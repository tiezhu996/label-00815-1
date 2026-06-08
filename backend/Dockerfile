FROM maven:3.9-eclipse-temurin-8 AS builder
WORKDIR /app
COPY pom.xml .
COPY maven-settings.xml /root/.m2/settings.xml
RUN mvn dependency:go-offline -B -s /root/.m2/settings.xml
COPY src ./src
RUN mvn package -DskipTests -B -s /root/.m2/settings.xml

FROM eclipse-temurin:8-jre
WORKDIR /app
ENV LANG=C.UTF-8
ENV LC_ALL=C.UTF-8
COPY --from=builder /app/target/*.jar app.jar
RUN mkdir -p /data/uploads/audio /data/uploads/images
COPY uploads/ /app/default-uploads/
EXPOSE 8080
COPY entrypoint.sh /entrypoint.sh
RUN chmod +x /entrypoint.sh
ENTRYPOINT ["/entrypoint.sh"]
