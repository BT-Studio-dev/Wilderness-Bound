FROM eclipse-temurin:25-jre-jammy

LABEL maintainer="Wilderness Bound"
LABEL description="Minecraft Paper 26.3 (Wilderness Bound) Server"

RUN apt-get update && apt-get install -y --no-install-recommends curl jq ca-certificates && rm -rf /var/lib/apt/lists/*

WORKDIR /data

EXPOSE 25565/tcp 25565/udp 25575/tcp

ENTRYPOINT ["/bin/bash", "start.sh"]
