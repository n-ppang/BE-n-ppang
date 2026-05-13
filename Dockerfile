FROM amazoncorretto:25-alpine
RUN apk add --no-cache fontconfig ttf-dejavu
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java", "-XX:+UseZGC", "-XX:+ZGenerational", "-jar", "/app.jar"]