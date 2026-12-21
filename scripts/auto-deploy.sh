#!/usr/bin/env bash
# Pull-based deployment for Easy Events.
#
# Run every 2 minutes on the server by the easy-events-deploy systemd timer.
# If main on GitHub has a new commit AND GitHub's CI checks for that commit
# passed, it updates the code and runs scripts/deploy.sh.
#
# Nothing has to reach into the server: no open ports, no AWS keys, no SSH.
#
#   Logs:            journalctl -u easy-events-deploy -f
#   Deploy now:      sudo systemctl start easy-events-deploy
#   Retry a failed:  rm ~/.easy-events-deploy/failed && sudo systemctl start easy-events-deploy
#
# Everything is inside main() so bash reads the whole script before running it.
# (git reset below may replace this very file while it runs.)

main() {
  set -euo pipefail

  local repo_dir branch required_checks state_dir
  repo_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
  branch="${DEPLOY_BRANCH:-main}"
  required_checks="${REQUIRED_CHECKS:-backend frontend desktop}"
  state_dir="${HOME}/.easy-events-deploy"
  mkdir -p "$state_dir"

  # Only one run at a time (a deploy can take longer than the timer interval).
  exec 9>"$state_dir/lock"
  if ! flock -n 9; then
    echo "Another deploy is still running; skipping."
    return 0
  fi

  cd "$repo_dir"

  # owner/repo from the git remote, e.g. atleib/easy-events-calendar
  local slug
  slug="$(git remote get-url origin | sed -E 's#(\.git)?$##; s#^.*github\.com[:/]##')"

  git fetch --quiet origin "$branch"
  local target deployed failed
  target="$(git rev-parse "origin/$branch")"
  deployed="$(cat "$state_dir/deployed" 2>/dev/null || git rev-parse HEAD)"
  failed="$(cat "$state_dir/failed" 2>/dev/null || true)"

  if [ "$target" = "$deployed" ]; then
    return 0                                   # nothing new
  fi
  if [ "$target" = "$failed" ]; then
    return 0                                   # already failed; waiting for a new commit
  fi

  local short="${target:0:7}"
  echo "New commit on $branch: $short. Checking CI results..."

  # Ask GitHub for this commit's check results (public repo: no token needed).
  local auth=()
  if [ -n "${GITHUB_TOKEN:-}" ]; then auth=(-H "Authorization: Bearer $GITHUB_TOKEN"); fi
  local runs
  runs="$(curl -fsS "${auth[@]}" -H 'Accept: application/vnd.github+json' \
            "https://api.github.com/repos/$slug/commits/$target/check-runs?per_page=100")"

  local name status conclusion
  for name in $required_checks; do
    status="$(jq -r --arg n "$name" '[.check_runs[] | select(.name == $n)] | sort_by(.started_at) | last | .status // "missing"' <<<"$runs")"
    conclusion="$(jq -r --arg n "$name" '[.check_runs[] | select(.name == $n)] | sort_by(.started_at) | last | .conclusion // ""' <<<"$runs")"

    if [ "$status" != "completed" ]; then
      echo "  $name: $status. Will check again next run."
      return 0
    fi
    if [ "$conclusion" != "success" ]; then
      echo "  $name: $conclusion. Not deploying $short."
      echo "$target" > "$state_dir/failed"
      return 0
    fi
    echo "  $name: success"
  done

  echo "All checks passed. Deploying $short..."
  git reset --hard --quiet "$target"

  if bash scripts/deploy.sh; then
    echo "$target" > "$state_dir/deployed"
    rm -f "$state_dir/failed"
    echo "Deployed $short successfully."
  else
    echo "$target" > "$state_dir/failed"
    echo "Deploy of $short FAILED. Fix and merge a new commit, or retry with:"
    echo "  rm $state_dir/failed && sudo systemctl start easy-events-deploy"
    return 1
  fi
}

main "$@"
exit $?
