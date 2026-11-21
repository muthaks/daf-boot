# DAF SOAP service: external create/cancel requests (the legacy approvalforum-soap) forwarded to the DAF API.
# Runtime values (AF_BASE, AF_TOKEN, AF_SOAP_USER, AF_SOAP_PASS) come from env.properties on the server.
FROM crsk-docker-private.rmb.co.za/base/openjdk:25-crsk

# The build stops here unless the base image carries at least this Java release: the first Temurin 25
# with the fix for the Base64 decoder memory corruption (Java4Shell). A build agent holding an older
# copy of the 25-crsk tag fails instead of shipping the vulnerable runtime.
ARG JAVA_MIN_RELEASE=25.0.5.1
RUN RELEASE=$(java -XshowSettings:properties -version 2>&1 | sed -n 's/^ *java.version = //p') \
    && echo "Java runtime $RELEASE, minimum $JAVA_MIN_RELEASE" \
    && test "$(printf '%s\n' "$JAVA_MIN_RELEASE" "$RELEASE" | sort -V | head -1)" = "$JAVA_MIN_RELEASE"

WORKDIR /app
COPY target/daf-soap.jar daf-soap.jar
EXPOSE 8080
# Exception messages as on the legacy Java 8: Java 15+ fills a NullPointerException's message ("Cannot invoke ...
# because ... is null") and the legacy code stores and returns e.getMessage(), which was null
ENV JAVA_TOOL_OPTIONS="-XX:-ShowCodeDetailsInExceptionMessages"
ENTRYPOINT ["java", "-jar", "/app/daf-soap.jar"]
