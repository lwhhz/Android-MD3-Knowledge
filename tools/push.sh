#!/usr/bin/env bash
# 探测可用的 GitHub 入口 IP 后推送当前分支。
#
# 背景：本机 github.com 的 DNS 会解析到不可达 IP，直接 git push 报
# "Failed to connect to github.com:443"。这里用 git 的 http.curloptResolve
# 指定 IP 绕过，不改系统 hosts、不改 git 全局配置。
# 细节与实测值见 00-Metadata/version-tracking.md 的「其它本机环境坑」。
#
# 用法：
#   tools/push.sh                 # 探测 IP -> fetch -> rebase -> push
#   tools/push.sh --check         # 只探测 IP
#   REMOTE_IP=140.82.121.3 tools/push.sh   # 跳过探测
#
# 凭据：优先 GITHUB_TOKEN 环境变量，其次仓库根目录的 token.txt（已 gitignore）。
set -euo pipefail

ROOT="$(git rev-parse --show-toplevel)"
cd "$ROOT"

CANDIDATES=(
  140.82.121.3 140.82.112.3 140.82.113.3 140.82.114.3
  140.82.120.3 140.82.116.3 20.205.243.166
)

BRANCH="$(git rev-parse --abbrev-ref HEAD)"

probe() {
  curl -sS -o /dev/null -w '%{http_code}' -m 6 \
    --resolve "github.com:443:$1" https://github.com 2>/dev/null || true
}

pick_ip() {
  if [[ -n "${REMOTE_IP:-}" ]]; then
    echo "$REMOTE_IP"
    return 0
  fi
  local ip code
  for ip in "${CANDIDATES[@]}"; do
    code="$(probe "$ip")"
    printf '  probe %-16s %s\n' "$ip" "${code:-000}" >&2
    if [[ "$code" == "200" ]]; then
      echo "$ip"
      return 0
    fi
  done
  return 1
}

ATTEMPTS="${PROBE_ATTEMPTS:-3}"
WAIT_SECS="${PROBE_WAIT:-15}"
IP=""
for ((i = 1; i <= ATTEMPTS; i++)); do
  echo "探测轮次 $i/$ATTEMPTS" >&2
  if IP="$(pick_ip)"; then
    break
  fi
  IP=""
  if (( i < ATTEMPTS )); then
    echo "没有可用 IP，${WAIT_SECS}s 后重试（本机 GitHub 出口时通时断）" >&2
    sleep "$WAIT_SECS"
  fi
done
if [[ -z "$IP" ]]; then
  echo "探测 $ATTEMPTS 轮仍无可用 IP。设置 REMOTE_IP=<ip>，或改用代理后重试。" >&2
  exit 1
fi
echo "入口 IP: $IP"
if [[ "${1:-}" == "--check" ]]; then
  exit 0
fi

TOKEN="${GITHUB_TOKEN:-}"
if [[ -z "$TOKEN" && -f token.txt ]]; then
  TOKEN="$(tr -d '\r\n' < token.txt)"
fi
if [[ -z "$TOKEN" ]]; then
  echo "缺少凭据：export GITHUB_TOKEN=... 或放置 token.txt" >&2
  exit 1
fi
export GITHUB_TOKEN="$TOKEN"

HELPER='!f() { echo username=x-access-token; echo "password=$GITHUB_TOKEN"; }; f'
GIT=(git -c "http.curloptResolve=github.com:443:$IP" -c "credential.helper=$HELPER")

echo "-> fetch"
"${GIT[@]}" fetch origin

echo "-> rebase origin/$BRANCH"
git rebase "origin/$BRANCH"

echo "-> push"
"${GIT[@]}" push origin "$BRANCH"

echo "-> 完成"
git status -sb
