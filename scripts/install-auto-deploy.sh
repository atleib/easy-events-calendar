#!/usr/bin/env bash
# One-time setup on the server. Run from the repo folder:
#   sudo bash scripts/install-auto-deploy.sh
set -euo pipefail

if [ "$(id -u)" -ne 0 ]; then
  echo "Please run with sudo: sudo bash scripts/install-auto-deploy.sh" >&2
  exit 1
fi

repo_dir="$(cd "$(dirname "$0")/.." && pwd)"
run_user="${SUDO_USER:-ubuntu}"

apt-get install -y -qq jq git curl >/dev/null

# Install the service and timer, pointing them at this repo and user.
sed -e "s#__REPO_DIR__#$repo_dir#g" -e "s#__USER__#$run_user#g" \
  "$repo_dir/deploy/systemd/easy-events-deploy.service" > /etc/systemd/system/easy-events-deploy.service
cp "$repo_dir/deploy/systemd/easy-events-deploy.timer" /etc/systemd/system/easy-events-deploy.timer

# Record the commit that is live right now, so the first run doesn't redeploy it.
state_dir="$(getent passwd "$run_user" | cut -d: -f6)/.easy-events-deploy"
sudo -u "$run_user" mkdir -p "$state_dir"
sudo -u "$run_user" git -C "$repo_dir" rev-parse HEAD | sudo -u "$run_user" tee "$state_dir/deployed" >/dev/null

systemctl daemon-reload
systemctl enable --now easy-events-deploy.timer

echo
echo "Auto-deploy is on. It checks GitHub every 2 minutes."
systemctl list-timers easy-events-deploy.timer --no-pager
echo
echo "Watch it:  journalctl -u easy-events-deploy -f"
