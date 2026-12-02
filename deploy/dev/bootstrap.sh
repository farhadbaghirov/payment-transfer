#!/usr/bin/env bash
# Runs on dev-vm as root: k3s that trusts GitHub identity tokens, then Postgres and HTTPS.
set -euo pipefail
cd "$(dirname "$0")"
: "${PUBLIC_HOST:?set PUBLIC_HOST}"
K3S_VERSION=v1.35.0+k3s1
export KUBECONFIG=/etc/rancher/k3s/k3s.yaml

mkdir -p /etc/rancher/k3s
install -m 600 auth.yaml /etc/rancher/k3s/auth.yaml
cat > /etc/rancher/k3s/config.yaml <<C
node-name: dev-vm
disable: [traefik]
kube-apiserver-arg:
  - authentication-config=/etc/rancher/k3s/auth.yaml
C
command -v k3s >/dev/null ||
  curl -sfL https://get.k3s.io | INSTALL_K3S_VERSION="$K3S_VERSION" sh -s -
until kubectl get nodes 2>/dev/null | grep -q ' Ready'; do sleep 3; done

for ns in dev web; do
  kubectl get namespace $ns >/dev/null 2>&1 || kubectl create namespace $ns
done
# without this, whoever may change the app could start a pod that owns the VM
kubectl label namespace dev --overwrite pod-security.kubernetes.io/enforce=baseline
kubectl apply -f rbac.yaml
kubectl -n dev get secret db >/dev/null 2>&1 ||
  kubectl -n dev create secret generic db --from-literal=password="$(head -c 24 /dev/urandom | base64 | tr -dc 'A-Za-z0-9')"
kubectl apply -f postgres.yaml
sed "s/PUBLIC_HOST/$PUBLIC_HOST/" web.yaml | kubectl apply -f -
kubectl -n dev rollout status statefulset/postgres --timeout=300s
kubectl -n web rollout status deployment/caddy --timeout=180s
