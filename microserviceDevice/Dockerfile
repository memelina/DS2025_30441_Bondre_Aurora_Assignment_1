# Build stage
FROM maven:3.9 AS build
ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /microserviceDevice/pom.xml
WORKDIR /microserviceDevice
RUN mvn dependency:go-offline
COPY ./src/ /microserviceDevice/src
RUN mvn clean install -DskipTests

# Runtime stage
FROM ghcr.io/graalvm/jdk-community:25
WORKDIR /microserviceDevice
COPY --from=build /microserviceDevice/target/microserviceDevice-0.0.1-SNAPSHOT.jar /microserviceDevice/microserviceDevice.jar
EXPOSE 8080
CMD ["java", "-jar", "microserviceDevice.jar"]
