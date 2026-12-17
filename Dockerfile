FROM eclipse-temurin:25-jre-noble

ARG WITH_OPTIONAL=false

RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates curl jq python3 tar \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system --gid 1000 minecraft \
    && useradd --system --uid 1000 --gid minecraft --create-home --home-dir /data minecraft

WORKDIR /opt/wilderness-bound

COPY plugins.json eula.txt server.properties bukkit.yml spigot.yml commands.yml start.sh ./
COPY config/ ./config/
COPY plugins/ ./plugins/
COPY scripts/ ./scripts/

RUN chmod +x start.sh scripts/*.sh \
    && if [ "$WITH_OPTIONAL" = "true" ]; then ./scripts/install.sh --with-optional; else ./scripts/install.sh; fi \
    && chown -R minecraft:minecraft /opt/wilderness-bound /data

USER minecraft
WORKDIR /data

# 25565/tcp = Java Edition; 19132/tcp = Bedrock NetherNet signaling; 19132/udp = Bedrock game traffic
EXPOSE 25565/tcp 19132/tcp 19132/udp

VOLUME ["/data"]

ENTRYPOINT ["/opt/wilderness-bound/scripts/docker-entrypoint.sh"]
