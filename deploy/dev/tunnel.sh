#!/usr/bin/env bash
# Runs in the GitHub job: signs in to Google with the job's identity and opens the tunnel.
set -euo pipefail
: "${PROJECT:?}" "${PROVIDER:?}"
CRED="$RUNNER_TEMP/gcp.json"
gcloud iam workload-identity-pools create-cred-config "$PROVIDER" \
  --service-account="github-deploy@$PROJECT.iam.gserviceaccount.com" \
  --credential-source-url="$ACTIONS_ID_TOKEN_REQUEST_URL&audience=https://iam.googleapis.com/$PROVIDER" \
  --credential-source-headers="Authorization=Bearer $ACTIONS_ID_TOKEN_REQUEST_TOKEN" \
  --credential-source-type=json --credential-source-field-name=value \
  --output-file="$CRED"
gcloud --quiet auth login --cred-file="$CRED"
nohup gcloud --project "$PROJECT" compute start-iap-tunnel dev-vm 6443 \
  --zone=europe-west3-a --local-host-port=127.0.0.1:6443 >"$RUNNER_TEMP/tunnel.log" 2>&1 &
for _ in $(seq 1 20); do
  if curl -ks -o /dev/null https://127.0.0.1:6443/; then exit 0; fi
  sleep 2
done
cat "$RUNNER_TEMP/tunnel.log"
exit 1
