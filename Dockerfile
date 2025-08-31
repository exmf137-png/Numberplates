FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
COPY target/alpr-cloud-0.1.0.jar app.jar
EXPOSE 8080
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

