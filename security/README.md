# CI Security Scans

Jenkins runs the scripts in this directory before publishing images:

- `scan-filesystem.sh` runs Gitleaks `v8.30.1` against repository history and Trivy `0.77.0` against the source tree, including dependency vulnerabilities, IaC misconfiguration, and secrets.
- `scan-images.sh` scans all 11 built CareFlow images with Trivy `0.77.0`.

Trivy exits nonzero for high or critical findings. Scans are blocking; there is no ignore policy configured. Keep the tool versions pinned in the scripts and review any proposed exception before adding it.
