# DAF MCP server: the daf-api endpoints as Model Context Protocol tools over Streamable HTTP (/mcp).
# Runtime values come from env.properties on the server (DAF_API_BASE, DAF_MCP_*); nothing is baked in.
FROM crsk-docker-private.rmb.co.za/base/openjdk:25-crsk

# The build stops here unless the base image carries at least this Java release: the first Temurin 25
# with the fix for the Base64 decoder memory corruption (Java4Shell). A build agent holding an older
# copy of the 25-crsk tag fails instead of shipping the vulnerable runtime.
ARG JAVA_MIN_RELEASE=25.0.5.1
RUN RELEASE=$(java -XshowSettings:properties -version 2>&1 | sed -n 's/^ *java.version = //p') \
    && echo "Java runtime $RELEASE, minimum $JAVA_MIN_RELEASE" \
    && test "$(printf '%s\n' "$JAVA_MIN_RELEASE" "$RELEASE" | sort -V | head -1)" = "$JAVA_MIN_RELEASE"

WORKDIR /app
COPY target/daf-mcp.jar daf-mcp.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xms256M", "-Xmx512M", "-jar", "/app/daf-mcp.jar"]
# The image has no wget, so bash sends the health request.
HEALTHCHECK --timeout=10s --interval=60s --retries=5 \
    CMD ["bash", "-c", "exec 3<>/dev/tcp/127.0.0.1/8080 && printf 'GET /actuator/health HTTP/1.0\r\nHost: 127.0.0.1\r\n\r\n' >&3 && read -r _ status _ <&3 && [[ $status == 2* ]]"]
