# Monitoring

Monitoring deployment and application metrics configuration live here and in the CareFlow Helm chart.

- `argocd/application.yaml` defines the pinned `kube-prometheus-stack` Argo CD application, internal Grafana/Prometheus services, and seven-day Prometheus retention.
- `grafana/careflow-services-dashboard.yaml` provisions request rate, 5xx rate, p95 latency, JVM heap, and process CPU panels.
- `prometheus/careflow-rules.yaml` defines alerts for unavailable scrape targets, sustained HTTP 5xx rates above five percent, and p95 latency above one second.
- The dashboard and alert rules are synchronized by separate Argo CD applications after the monitoring stack is installed.
- The CareFlow Helm chart creates the `monitoring` namespace, reads Grafana credentials from Secrets Manager, and conditionally renders the ServiceMonitor. See `kubernetes/helm/careflow/`.
- All ten Spring applications publish HTTP request histograms for p95 calculations. Jenkins leaves the ServiceMonitor disabled until the Prometheus Operator CRD is installed.
- Terraform configures CloudWatch Container Insights and seven-day log retention for EKS workloads.

Follow the installation order in `devops/jenkins/README.md`: deploy CareFlow and its Grafana ExternalSecret, install the monitoring Argo CD application, sync the dashboard and alert-rule applications, then enable the ServiceMonitor in Jenkins.

Prometheus evaluates these alerts, but no email, chat, or other alert notification receiver is configured yet. Grafana and Prometheus use internal services, seven-day metrics retention, and no persistent Grafana storage.
