# syntax=docker/dockerfile:1

FROM eclipse-temurin:21-jdk AS java-build
WORKDIR /src
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
COPY src ./src
RUN chmod +x gradlew && ./gradlew --no-daemon clean jar

FROM node:22-bookworm-slim AS tools-build
WORKDIR /src
COPY tools-manifest.json ./
COPY scripts/sync-tools.mjs ./scripts/sync-tools.mjs
ARG TARGETARCH
RUN case "$TARGETARCH" in \
      amd64) target=linux-x64 ;; \
      arm64) target=linux-arm64 ;; \
      *) echo "Unsupported container architecture: $TARGETARCH" >&2; exit 1 ;; \
    esac \
    && node scripts/sync-tools.mjs --target="$target" --tools-dir=/out/tools

FROM eclipse-temurin:21-jre
LABEL org.opencontainers.image.title="MediaSteru"
LABEL org.opencontainers.image.description="Headless MediaSteru download service"

ENV HOME=/tmp \
    MEDIASTERU_DOWNLOAD_DIR=/downloads \
    MEDIASTERU_DEFAULT_FORMAT=mp4 \
    MEDIASTERU_DEFAULT_QUALITY=1080

WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl ca-certificates \
    && rm -rf /var/lib/apt/lists/* \
    && mkdir -p /app/tools /downloads \
    && chown -R 1000:1000 /downloads

COPY --from=java-build /src/build/libs/MediaSteru-*.jar /app/MediaSteru.jar
COPY --from=tools-build /out/tools/ /app/tools/
RUN chmod +x /app/tools/yt-dlp-* /app/tools/ffmpeg-* /app/tools/deno-*

VOLUME ["/downloads"]
EXPOSE 8765
HEALTHCHECK --interval=30s --timeout=5s --start-period=15s --retries=3 \
  CMD curl -fsS http://127.0.0.1:8765/ping >/dev/null || exit 1

USER 1000:1000
CMD ["java", "-Djava.awt.headless=true", "-Duser.home=/tmp", "-jar", "/app/MediaSteru.jar", "--server"]
