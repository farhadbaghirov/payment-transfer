#!/usr/bin/env bash
# Puts one image on dev. If it does not become healthy, the old version comes back and this fails.
set -euo pipefail
cd "$(dirname "$0")"
IMAGE="${1:?image}"
: "${DEV_URL:?}"
export KUBECONFIG="${KUBECONFIG:-$PWD/kubeconfig.yaml}"

undo() {
  echo "Not healthy, going back to the previous version"
  kubectl -n dev get pods || true
  kubectl -n dev logs deployment/payment-transfer --all-pods --tail=40 || true
  kubectl -n dev rollout undo deployment/payment-transfer
  kubectl -n dev rollout status deployment/payment-transfer --timeout=180s
  exit 1
}
healthy() {
  kubectl -n dev rollout status deployment/payment-transfer --timeout=200s || return 1
  kubectl -n dev get pods -l app=payment-transfer --field-selector=status.phase=Running \
    -o jsonpath='{range .items[*]}{.spec.containers[0].image}{"\n"}{end}' | grep -qxF "$IMAGE" || return 1
  for _ in $(seq 1 15); do
    if curl -fsS -m 5 -o /dev/null "$DEV_URL/api/accounts"; then return 0; fi
    sleep 2
  done
  return 1
}

sed "s|image: IMAGE|image: $IMAGE|" app.yaml | kubectl apply -f -
healthy || undo
echo "$IMAGE is serving $DEV_URL"
