# Jenkins CI/CD

The root `Jenkinsfile` is intended for a Jenkins Multibranch Pipeline.

## Agent requirements

Create a Linux agent with the label `careflow-linux-docker` and install:

- JDK 25
- Maven 3.9 or later
- Node.js 22 and npm
- Docker Engine with Docker Compose v2
- `curl`

Use Docker Compose v2.20 or later. Give the agent enough memory and disk for the backend tests and full Compose stack. Configure one executor on this dedicated agent to prevent parallel branch builds from colliding on published ports. Do not share its Docker daemon with a developer stack.

## Jenkins setup

Install the Pipeline: Multibranch and Credentials Binding plugins.

1. Create a Jenkins **Username with password** credential with ID `dockerhub-credentials`. Use a Docker Hub access token as the password.
2. Create a **Multibranch Pipeline** job for this repository and let Jenkins discover the root `Jenkinsfile`.
3. Configure the repository's main branch as `main`. Only that branch publishes images.

The pipeline validates Compose configuration, starts a temporary PostgreSQL database for backend tests, runs the frontend checks, builds all application images, and starts the complete stack for health and HTTP smoke checks. It pushes the 11 application images to the `satishpolaka` Docker Hub namespace using the commit SHA as the tag. PostgreSQL is not pushed. Set `IMAGE_NAMESPACE` in the pipeline if the registry namespace changes.

CI uses the non-secret placeholders in `.env.example`; it never reads or publishes the developer's `.env`. The uniquely named Compose project and database volume are removed after the run. Local Compose use keeps the `1.0.0` image-tag default unless `IMAGE_TAG` is set.
