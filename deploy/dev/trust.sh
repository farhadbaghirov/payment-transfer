#!/usr/bin/env bash
# Runs on a laptop with gcloud: lets the deploy job on main open a tunnel to one port of dev-vm.
set -euo pipefail
: "${PROJECT:?set PROJECT}"
ZONE=europe-west3-a
REPO_ID=704594948
SA="github-deploy@$PROJECT.iam.gserviceaccount.com"
g() { gcloud --project "$PROJECT" --quiet "$@"; }

g services enable iam.googleapis.com sts.googleapis.com iamcredentials.googleapis.com
NUMBER=$(g projects describe "$PROJECT" --format='value(projectNumber)')
POOL="projects/$NUMBER/locations/global/workloadIdentityPools/github"

g iam workload-identity-pools describe github --location=global >/dev/null 2>&1 ||
  g iam workload-identity-pools create github --location=global
g iam workload-identity-pools providers describe payment-transfer --location=global --workload-identity-pool=github >/dev/null 2>&1 ||
  g iam workload-identity-pools providers create-oidc payment-transfer \
    --location=global --workload-identity-pool=github \
    --issuer-uri=https://token.actions.githubusercontent.com \
    --attribute-mapping=google.subject=assertion.sub,attribute.repository_id=assertion.repository_id \
    --attribute-condition="assertion.repository_id == '$REPO_ID' && assertion.ref == 'refs/heads/main' && assertion.environment == 'dev'"
g iam service-accounts describe "$SA" >/dev/null 2>&1 || {
  g iam service-accounts create github-deploy
  until g iam service-accounts describe "$SA" >/dev/null 2>&1; do sleep 3; done
}
g iam service-accounts add-iam-policy-binding "$SA" \
  --role=roles/iam.workloadIdentityUser \
  --member="principalSet://iam.googleapis.com/$POOL/attribute.repository_id/$REPO_ID" >/dev/null

g iam roles describe devTunnel >/dev/null 2>&1 ||
  g iam roles create devTunnel --title="See dev-vm for a tunnel" --permissions=compute.instances.get
for i in 1 2 3 4 5 6; do # a new role takes a while to appear
  g compute instances add-iam-policy-binding dev-vm --zone="$ZONE" \
    --role="projects/$PROJECT/roles/devTunnel" --member="serviceAccount:$SA" >/dev/null && break
  [ "$i" -lt 6 ] || exit 1
  sleep 20
done
# gcloud has no command for the tunnel policy of one VM
curl -fsS -X POST "https://iap.googleapis.com/v1/projects/$NUMBER/iap_tunnel/zones/$ZONE/instances/dev-vm:setIamPolicy" \
  -H @<(echo "Authorization: Bearer $(gcloud auth print-access-token)") \
  -H "x-goog-user-project: $PROJECT" -H 'Content-Type: application/json' -d @- <<J >/dev/null
{"policy": {"version": 3, "bindings": [{
  "role": "roles/iap.tunnelResourceAccessor",
  "members": ["serviceAccount:$SA"],
  "condition": {"title": "kubernetes only", "expression": "destination.port == 6443"}}]}}
J
echo "provider: $POOL/providers/payment-transfer"
echo "account:  $SA"
