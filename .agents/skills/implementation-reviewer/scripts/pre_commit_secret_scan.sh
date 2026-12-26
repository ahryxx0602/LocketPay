#!/usr/bin/env bash
# LocketPay Pre-Commit Security & Secret Scanner
# Prevents hardcoded passwords, sample Word@123 credentials, raw BCrypt hashes, private keys, and .gitignore leaks.

set -euo pipefail

REPO_ROOT=$(git rev-parse --show-toplevel 2>/dev/null || pwd)
cd "$REPO_ROOT"

echo "=== [LOCKETPAY SECURITY & SECRET SCANNER] Scanning repository ==="

ISSUES_FOUND=0

# 1. Ensure internal workflow directories (plans/, reviews/, reports/) remain ignored by Git
for dir in plans reviews reports; do
  if [ -d "$dir" ]; then
    TRACKED=$(git status --porcelain "$dir" 2>/dev/null || true)
    if [ -n "$TRACKED" ]; then
      echo "[CRITICAL] Directory '$dir/' is not ignored by .gitignore! Internal planning/review notes must not be pushed."
      ISSUES_FOUND=$((ISSUES_FOUND + 1))
    fi
  fi
done

# 2. Scan tracked/staged files for forbidden sample passwords or real secrets
SUSPICIOUS_PATTERNS='(Password@123|Admin@123|Customer@123|User@123|NewSecret123|BEGIN RSA PRIVATE KEY|BEGIN OPENSSH PRIVATE KEY|BEGIN PRIVATE KEY|AKIA[0-9A-Z]{16}|AIza[0-9A-Za-z_-]{35}|ghp_[A-Za-z0-9]{36})'

MATCHES=$(git grep -I -n -E "$SUSPICIOUS_PATTERNS" -- . ':!*.lock' ':!.agents/skills/implementation-reviewer/scripts/pre_commit_secret_scan.sh' 2>/dev/null || true)
if [ -n "$MATCHES" ]; then
  echo "[CRITICAL] Forbidden credential pattern or secret key detected in tracked files:"
  echo "$MATCHES"
  ISSUES_FOUND=$((ISSUES_FOUND + 1))
fi

# 3. Check for committed Firebase / Google Cloud service account JSON keys
SERVICE_ACCOUNTS=$(git grep -I -n -E '"type":\s*"service_account"' -- . ':!.agents/skills/implementation-reviewer/scripts/pre_commit_secret_scan.sh' 2>/dev/null || true)
if [ -n "$SERVICE_ACCOUNTS" ]; then
  echo "[CRITICAL] Google/Firebase service_account JSON key detected in tracked files:"
  echo "$SERVICE_ACCOUNTS"
  ISSUES_FOUND=$((ISSUES_FOUND + 1))
fi

# 4. Check for hardcoded BCrypt hashes
BCRYPT_MATCHES=$(git grep -I -n -E '\$2[aby]\$[0-9]{2}\$[./A-Za-z0-9]{53}' -- . ':!.agents/skills/implementation-reviewer/scripts/pre_commit_secret_scan.sh' 2>/dev/null || true)
if [ -n "$BCRYPT_MATCHES" ]; then
  echo "[HIGH] Hardcoded BCrypt hash detected in tracked files:"
  echo "$BCRYPT_MATCHES"
  ISSUES_FOUND=$((ISSUES_FOUND + 1))
fi

if [ "$ISSUES_FOUND" -gt 0 ]; then
  echo "=== [FAIL] Secret Scanner detected $ISSUES_FOUND security issue(s). Remediate before commit/push. ==="
  exit 1
fi

echo "=== [PASS] Zero hardcoded secrets or gitignore leaks detected. ==="
exit 0
