#!/usr/bin/env bash
set -euo pipefail

# Wilderness-Bound installer & updater (Paper 26.3 + Java/Bedrock plugins)
# Reads plugins.json and downloads server.jar + plugins/*.jar with checksum verification
# where provided by upstream APIs. Existing configuration files are never overwritten.

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
MANIFEST="${ROOT_DIR}/plugins.json"
PLUGINS_DIR="${ROOT_DIR}/plugins"

WITH_OPTIONAL=false
PAPER_ONLY=false
PLUGINS_ONLY=false
SKIP_EXISTING=false
DRY_RUN=false
ONLY_NAME=""
ONLY_SOURCE=""

usage() {
  cat <<'EOF'
Usage: ./scripts/install.sh [options]

Options:
  --with-optional       Also download optional plugins (ChunkyBorder)
  --paper-only          Download only Paper server.jar
  --plugins-only        Download only plugins (skip server.jar)
  --skip-existing       Skip files that already exist on disk
  --only <name>         Download only the plugin with matching name (case-insensitive)
  --only-source <type>  Download only plugins from a specific source (e.g. github-release)
  --dry-run             Resolve download URLs and checksums without downloading files
  -h, --help            Show this help message

Environment:
  GITHUB_TOKEN          Optional token to raise GitHub API rate limits (recommended in CI)
  MANIFEST              Override path to plugins.json
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --with-optional) WITH_OPTIONAL=true; shift ;;
    --paper-only) PAPER_ONLY=true; shift ;;
    --plugins-only) PLUGINS_ONLY=true; shift ;;
    --skip-existing) SKIP_EXISTING=true; shift ;;
    --dry-run) DRY_RUN=true; shift ;;
    --only) ONLY_NAME="${2:?Missing value for --only}"; PLUGINS_ONLY=true; shift 2 ;;
    --only-source) ONLY_SOURCE="${2:?Missing value for --only-source}"; PLUGINS_ONLY=true; shift 2 ;;
    -h|--help) usage; exit 0 ;;
    *) echo "Unknown option: $1" >&2; usage >&2; exit 2 ;;
  esac
done

for cmd in curl jq; do
  if ! command -v "$cmd" >/dev/null 2>&1; then
    echo "Error: required command '$cmd' not found. Please install $cmd first." >&2
    exit 1
  fi
done

if [[ ! -f "$MANIFEST" ]]; then
  echo "Error: manifest not found at $MANIFEST" >&2
  exit 1
fi

USER_AGENT="$(jq -r '.user_agent' "$MANIFEST")"
mkdir -p "$PLUGINS_DIR"

verify_hash() {
  local algo="$1" expected="$2" file="$3"
  [[ -z "$expected" || "$expected" == "null" ]] && return 0

  local actual=""
  case "$algo" in
    sha256)
      if command -v sha256sum >/dev/null 2>&1; then
        actual="$(sha256sum "$file" | awk '{print $1}')"
      elif command -v shasum >/dev/null 2>&1; then
        actual="$(shasum -a 256 "$file" | awk '{print $1}')"
      else
        echo "  [warn] sha256sum/shasum unavailable; skipping checksum check"
        return 0
      fi
      ;;
    sha512)
      if command -v sha512sum >/dev/null 2>&1; then
        actual="$(sha512sum "$file" | awk '{print $1}')"
      elif command -v shasum >/dev/null 2>&1; then
        actual="$(shasum -a 512 "$file" | awk '{print $1}')"
      else
        echo "  [warn] sha512sum/shasum unavailable; skipping checksum check"
        return 0
      fi
      ;;
  esac

  if [[ "${actual,,}" != "${expected,,}" ]]; then
    echo "  [error] ${algo} mismatch for $(basename "$file")!" >&2
    echo "          expected: $expected" >&2
    echo "          actual:   $actual" >&2
    rm -f "$file"
    return 1
  fi
  echo "  [ok] ${algo} verified"
}

fetch_json() {
  local url="$1"
  curl -fsSL --retry 3 --retry-delay 2 -H "User-Agent: ${USER_AGENT}" -H "Accept: application/json" "$url"
}

fetch_github_json() {
  local url="$1"
  if [[ -n "${GITHUB_TOKEN:-}" ]]; then
    curl -fsSL --retry 3 --retry-delay 2 \
      -H "User-Agent: ${USER_AGENT}" \
      -H "Accept: application/vnd.github+json" \
      -H "Authorization: Bearer ${GITHUB_TOKEN}" \
      "$url"
  else
    curl -fsSL --retry 3 --retry-delay 2 \
      -H "User-Agent: ${USER_AGENT}" \
      -H "Accept: application/vnd.github+json" \
      "$url"
  fi
}

download_file() {
  local url="$1" dest="$2" algo="${3:-}" hash="${4:-}"
  if [[ "$DRY_RUN" == true ]]; then
    echo "  [dry-run] -> $dest"
    echo "            url: $url"
    [[ -n "$hash" && "$hash" != "null" ]] && echo "            ${algo}: $hash"
    return 0
  fi

  local tmp="${dest}.tmp.$$"
  trap 'rm -f "$tmp"' RETURN
  curl -fsSL --retry 3 --retry-delay 2 -H "User-Agent: ${USER_AGENT}" -o "$tmp" "$url"
  verify_hash "$algo" "$hash" "$tmp"
  mv -f "$tmp" "$dest"
  trap - RETURN
  echo "  [saved] $dest ($(du -h "$dest" | awk '{print $1}'))"
}

install_paper() {
  local project version channel output dest
  project="$(jq -r '.server.project' "$MANIFEST")"
  version="$(jq -r '.server.version' "$MANIFEST")"
  channel="$(jq -r '.server.channel' "$MANIFEST")"
  output="$(jq -r '.server.output' "$MANIFEST")"
  dest="${ROOT_DIR}/${output}"

  echo "==> Paper ${version} (${channel})"
  if [[ "$SKIP_EXISTING" == true && -f "$dest" ]]; then
    echo "  [skip] $dest already exists"
    return 0
  fi

  local builds_json build_json build_id url sha256
  builds_json="$(fetch_json "https://fill.papermc.io/v3/projects/${project}/versions/${version}/builds")"
  if echo "$builds_json" | jq -e 'type == "object" and .ok == false' >/dev/null 2>&1; then
    echo "  [error] PaperMC API error: $(echo "$builds_json" | jq -r '.message // "unknown"')" >&2
    return 1
  fi

  build_json="$(echo "$builds_json" | jq -c --arg ch "$channel" 'first(.[] | select(.channel == $ch))')"
  if [[ -z "$build_json" || "$build_json" == "null" ]]; then
    echo "  [error] No ${channel} build found for Paper ${version}" >&2
    return 1
  fi

  build_id="$(echo "$build_json" | jq -r '.id')"
  url="$(echo "$build_json" | jq -r '.downloads["server:default"].url')"
  sha256="$(echo "$build_json" | jq -r '.downloads["server:default"].checksums.sha256')"
  echo "  build #${build_id}"
  download_file "$url" "$dest" "sha256" "$sha256"
}

install_plugin() {
  local entry="$1"
  local name source output optional dest
  name="$(echo "$entry" | jq -r '.name')"
  source="$(echo "$entry" | jq -r '.source')"
  output="$(echo "$entry" | jq -r '.output')"
  optional="$(echo "$entry" | jq -r '.optional // false')"
  dest="${PLUGINS_DIR}/${output}"

  if [[ -n "$ONLY_NAME" && "${name,,}" != "${ONLY_NAME,,}" ]]; then
    return 0
  fi
  if [[ "$optional" == "true" && "$WITH_OPTIONAL" == false && -z "$ONLY_NAME" ]]; then
    return 0
  fi
  if [[ -n "$ONLY_SOURCE" && "$source" != "$ONLY_SOURCE" ]]; then
    return 0
  fi

  echo "==> ${name} (${source})"
  if [[ "$SKIP_EXISTING" == true && -f "$dest" ]]; then
    echo "  [skip] $dest already exists"
    return 0
  fi

  local url="" algo="" hash=""

  case "$source" in
    geyser-v2)
      local project version dl_key meta build_num resolved_ver
      project="$(echo "$entry" | jq -r '.project')"
      version="$(echo "$entry" | jq -r '.version')"
      dl_key="$(echo "$entry" | jq -r '.download')"
      meta="$(fetch_json "https://download.geysermc.org/v2/projects/${project}/versions/${version}/builds/latest")"
      resolved_ver="$(echo "$meta" | jq -r '.version')"
      build_num="$(echo "$meta" | jq -r '.build')"
      algo="sha256"
      hash="$(echo "$meta" | jq -r --arg k "$dl_key" '.downloads[$k].sha256')"
      url="https://download.geysermc.org/v2/projects/${project}/versions/${resolved_ver}/builds/${build_num}/downloads/${dl_key}"
      echo "  version ${resolved_ver} (build #${build_num})"
      ;;

    luckperms)
      local platform meta lp_ver
      platform="$(echo "$entry" | jq -r '.platform')"
      meta="$(fetch_json "https://metadata.luckperms.net/data/all")"
      lp_ver="$(echo "$meta" | jq -r '.version')"
      url="$(echo "$meta" | jq -r --arg p "$platform" '.downloads[$p]')"
      echo "  version ${lp_ver}"
      ;;

    github-release)
      local repo regex inc_pre rel tag asset digest
      repo="$(echo "$entry" | jq -r '.repo')"
      regex="$(echo "$entry" | jq -r '.asset_regex')"
      inc_pre="$(echo "$entry" | jq -r '.include_prerelease // false')"
      if [[ "$inc_pre" == "true" ]]; then
        rel="$(fetch_github_json "https://api.github.com/repos/${repo}/releases?per_page=10" | jq -c 'first(.[] | select(.draft == false))')"
      else
        rel="$(fetch_github_json "https://api.github.com/repos/${repo}/releases/latest")"
      fi
      tag="$(echo "$rel" | jq -r '.tag_name')"
      asset="$(echo "$rel" | jq -c --arg re "$regex" 'first(.assets[] | select(.name | test($re)))')"
      if [[ -z "$asset" || "$asset" == "null" ]]; then
        echo "  [error] No asset matching /${regex}/ in ${repo}@${tag}" >&2
        return 1
      fi
      url="$(echo "$asset" | jq -r '.browser_download_url')"
      digest="$(echo "$asset" | jq -r '.digest // empty')"
      if [[ "$digest" == sha256:* ]]; then
        algo="sha256"
        hash="${digest#sha256:}"
      fi
      echo "  release ${tag} ($(echo "$asset" | jq -r '.name'))"
      ;;

    modrinth)
      local project loaders_json game_ver versions chosen file_obj
      project="$(echo "$entry" | jq -r '.project')"
      loaders_json="$(echo "$entry" | jq -c '.loaders')"
      game_ver="$(echo "$entry" | jq -r '.game_version')"
      versions="$(curl -fsSLG --retry 3 --retry-delay 2 \
        -H "User-Agent: ${USER_AGENT}" \
        --data-urlencode "loaders=${loaders_json}" \
        --data-urlencode "game_versions=[\"${game_ver}\"]" \
        "https://api.modrinth.com/v2/project/${project}/version")"
      # Modrinth returns newest first; prefer newest release (paper first), then beta, then alpha.
      chosen="$(echo "$versions" | jq -c '
        first(.[] | select(.version_type == "release" and (.loaders | index("paper"))))
        // first(.[] | select(.version_type == "release"))
        // first(.[] | select(.version_type == "beta" and (.loaders | index("paper"))))
        // first(.[] | select(.version_type == "beta"))
        // .[0]
      ')"
      if [[ -z "$chosen" || "$chosen" == "null" ]]; then
        echo "  [error] No Modrinth file for ${project} (loaders=${loaders_json}, mc=${game_ver})" >&2
        return 1
      fi
      file_obj="$(echo "$chosen" | jq -c '(first(.files[] | select(.primary == true))) // .files[0]')"
      url="$(echo "$file_obj" | jq -r '.url')"
      algo="sha512"
      hash="$(echo "$file_obj" | jq -r '.hashes.sha512 // empty')"
      echo "  version $(echo "$chosen" | jq -r '.version_number') [$(echo "$chosen" | jq -r '.version_type')] ($(echo "$file_obj" | jq -r '.filename'))"
      ;;

    jenkins)
      local job_url regex build_json build_num artifact rel_path
      job_url="$(echo "$entry" | jq -r '.job_url')"
      regex="$(echo "$entry" | jq -r '.asset_regex')"
      build_json="$(fetch_json "${job_url}/lastSuccessfulBuild/api/json")"
      build_num="$(echo "$build_json" | jq -r '.number')"
      artifact="$(echo "$build_json" | jq -c --arg re "$regex" 'first(.artifacts[] | select(.fileName | test($re)))')"
      if [[ -z "$artifact" || "$artifact" == "null" ]]; then
        echo "  [error] No artifact matching /${regex}/ in ${job_url}#${build_num}" >&2
        return 1
      fi
      rel_path="$(echo "$artifact" | jq -r '.relativePath')"
      url="${job_url}/${build_num}/artifact/${rel_path}"
      echo "  build #${build_num} ($(echo "$artifact" | jq -r '.fileName'))"
      ;;

    *)
      echo "  [error] Unsupported source: ${source}" >&2
      return 1
      ;;
  esac

  if [[ -z "$url" || "$url" == "null" ]]; then
    echo "  [error] Failed to resolve download URL for ${name}" >&2
    return 1
  fi

  download_file "$url" "$dest" "$algo" "$hash"
}

if [[ "$PLUGINS_ONLY" == false ]]; then
  install_paper
fi

if [[ "$PAPER_ONLY" == false ]]; then
  while IFS= read -r plugin_json; do
    install_plugin "$plugin_json"
  done < <(jq -c '.plugins[]' "$MANIFEST")
fi

echo ""
echo "Done! Next steps:"
echo "  1. Read Mojang's EULA (https://aka.ms/MinecraftEULA) and set eula=true in eula.txt."
echo "  2. Open port 25565/TCP (Java) and your Bedrock port (default 19132 TCP+UDP)."
echo "     If using a hosting panel (Pterodactyl), update plugins/Geyser-Spigot/config.yml -> bedrock.port."
echo "  3. Start the server with Java 25 (./start.sh or your panel's Java 25 image)."
echo "  4. Once started, run the commands in scripts/world-setup-commands.txt to create lobby & pvp."
