#!/usr/bin/env bash
# Rebuilds and restarts Easy Events on the server.
# Run by the GitHub Actions deploy job (after it has pulled the latest main),
# or by hand on the server:  cd ~/easy-events-calendar && bash scripts/deploy.sh
set -euo pipefail
cd "$(dirname "$0")/.."

echo "Deploying commit $(git rev-parse --short HEAD) on $(hostname) at $(date -u +%FT%TZ)"

# 1. Build the new image first. The old app keeps serving while this runs.
docker compose build

# 2. Apply any Caddyfile changes (e.g. the retry setting) before the app restarts.
#    A reload keeps existing connections and HTTPS running.
if [ -n "$(docker compose ps -q caddy)" ]; then
  docker compose exec -T caddy caddy reload --config /etc/caddy/Caddyfile --adapter caddyfile
fi

# 3. Replace only the containers whose image or config changed.
#    Caddy holds incoming requests while the app restarts (lb_try_duration).
docker compose up -d --remove-orphans

# 4. Wait for the app to report healthy.
for i in $(seq 1 30); do
  if docker compose exec -T app wget -qO- http://localhost:8080/api/health >/dev/null 2>&1; then
    echo "App is up."
    break
  fi
  sleep 5
done

# 5. Free disk space from old image layers.
docker image prune -f >/dev/null

docker compose ps
