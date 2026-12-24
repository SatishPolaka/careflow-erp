#!/bin/bash
set -euo pipefail

dnf install -y java-21-amazon-corretto-headless
curl --fail --silent --show-error \
  --output /etc/yum.repos.d/jenkins.repo \
  https://pkg.jenkins.io/rpm-stable/jenkins.repo
rpm --import https://pkg.jenkins.io/rpm-stable/jenkins.io-2023.key
dnf install -y jenkins
systemctl enable --now jenkins
