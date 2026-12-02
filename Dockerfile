FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src/main src/main
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -Dmaven.test.skip=true package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system beautyshop && useradd --system --gid beautyshop beautyshop && mkdir -p /app/uploads && chown beautyshop:beautyshop /app /app/uploads
COPY --from=build /build/target/beautyshop-*.jar /app/beautyshop.jar
COPY assets-raw/products assets-raw/products
USER beautyshop
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/beautyshop.jar"]
