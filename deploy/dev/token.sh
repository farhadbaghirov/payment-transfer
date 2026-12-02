#!/usr/bin/env bash
# Runs in the GitHub job: gives kubectl a fresh identity token.
set -euo pipefail
curl -fsS -H @<(echo "Authorization: Bearer $ACTIONS_ID_TOKEN_REQUEST_TOKEN") \
  "$ACTIONS_ID_TOKEN_REQUEST_URL&audience=payment-transfer-dev" |
  jq '{apiVersion: "client.authentication.k8s.io/v1", kind: "ExecCredential", status: {token: .value}}'
