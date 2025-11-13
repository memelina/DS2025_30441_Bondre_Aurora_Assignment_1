# Build stage
FROM maven:3.9 AS build
ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

WORKDIR /auth
COPY ./pom.xml /auth/pom.xml
RUN mvn dependency:go-offline
COPY ./src/ /auth/src
RUN mvn clean install -DskipTests

# Runtime stage
FROM ghcr.io/graalvm/jdk-community:25
WORKDIR /auth
COPY --from=build /auth/target/auth-0.0.1-SNAPSHOT.jar /auth/auth.jar
EXPOSE 8080
CMD ["java", "-jar", "auth.jar"]
