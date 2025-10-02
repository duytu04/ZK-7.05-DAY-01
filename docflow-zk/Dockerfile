FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./
COPY ../pom.xml ../pom.xml
COPY src ./src
RUN mvn -q package -DskipTests

FROM tomcat:10.1
COPY --from=build /workspace/target/docflow-zk-*.war /usr/local/tomcat/webapps/docflow.war
EXPOSE 8080
