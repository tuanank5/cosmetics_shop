# syntax=docker/dockerfile:1
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src/main src/main
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -Dmaven.test.skip=true package

FROM mcr.microsoft.com/powershell:7.4-debian-12 AS demo
RUN apt-get update \
    && apt-get install -y --no-install-recommends mariadb-client \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /demo
COPY scripts/docker-team-seed.ps1 scripts/seed-demo-orders.ps1 scripts/
COPY scripts/internal/seed-demo-catalog.ps1 scripts/internal/docker-team-seed-target.ps1 scripts/internal/
COPY docs/data/product-research.csv docs/data/
COPY assets-raw/products assets-raw/products
ENTRYPOINT ["pwsh", "-NoLogo", "-NoProfile", "-File", "/demo/scripts/docker-team-seed.ps1"]

FROM eclipse-temurin:21-jre AS app
WORKDIR /app
RUN if ! command -v curl >/dev/null; then \
        apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*; \
    fi \
    && groupadd --system beautyshop \
    && useradd --system --gid beautyshop --home-dir /app beautyshop \
    && install -d -o beautyshop -g beautyshop /app/uploads /app/runtime-private
COPY --from=build /build/target/beautyshop-*.jar /app/beautyshop.jar
COPY assets-raw/products assets-raw/products
USER beautyshop
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/beautyshop.jar"]
