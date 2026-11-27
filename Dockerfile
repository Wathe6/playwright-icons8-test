# Keep this version in sync with playwrightVersion in build.gradle.
FROM mcr.microsoft.com/playwright/java:v1.58.0-noble

WORKDIR /tests
ENV GRADLE_USER_HOME=/opt/gradle-cache \
    PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1 \
    HEADLESS=true

COPY gradle/ gradle/
COPY gradlew gradlew.bat build.gradle settings.gradle gradle.properties ./
COPY src/ src/
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew \
    && ./gradlew --no-daemon testClasses unpackAllure

COPY docker/entrypoint.sh /usr/local/bin/run-tests
RUN sed -i 's/\r$//' /usr/local/bin/run-tests && chmod +x /usr/local/bin/run-tests
ENTRYPOINT ["/usr/local/bin/run-tests"]
CMD ["clean", "test"]
