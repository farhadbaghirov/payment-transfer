#!/usr/bin/env bash
# Runs on a laptop with gcloud: network, firewall, address and VM for dev.
set -euo pipefail
: "${PROJECT:?set PROJECT}"
REGION=europe-west3
ZONE=europe-west3-a
g() { gcloud --project "$PROJECT" --quiet "$@"; }

g compute networks describe dev-net >/dev/null 2>&1 ||
  g compute networks create dev-net --subnet-mode=custom
g compute networks subnets describe dev-subnet --region="$REGION" >/dev/null 2>&1 ||
  g compute networks subnets create dev-subnet --network=dev-net --region="$REGION" --range=10.50.0.0/24
g compute firewall-rules describe dev-allow-iap >/dev/null 2>&1 ||
  g compute firewall-rules create dev-allow-iap --network=dev-net --source-ranges=35.235.240.0/20 --allow=tcp:22,tcp:6443
g compute firewall-rules describe dev-allow-web >/dev/null 2>&1 ||
  g compute firewall-rules create dev-allow-web --network=dev-net --source-ranges=0.0.0.0/0 --allow=tcp:80,tcp:443
g compute addresses describe dev-ip --region="$REGION" >/dev/null 2>&1 ||
  g compute addresses create dev-ip --region="$REGION"
g compute instances describe dev-vm --zone="$ZONE" >/dev/null 2>&1 ||
  g compute instances create dev-vm --zone="$ZONE" --machine-type=e2-medium \
    --network=dev-net --subnet=dev-subnet --address=dev-ip \
    --image-family=ubuntu-2404-lts-amd64 --image-project=ubuntu-os-cloud \
    --boot-disk-size=20GB --boot-disk-type=pd-balanced \
    --no-service-account --no-scopes
g compute addresses describe dev-ip --region="$REGION" --format='value(address)'
