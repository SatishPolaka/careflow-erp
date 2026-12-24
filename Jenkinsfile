pipeline {
    agent { label 'careflow-linux-docker' }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        COMPOSE_PROJECT_NAME = "careflow-ci-${BUILD_NUMBER}-${EXECUTOR_NUMBER}"
        DOCKER_CONFIG = "${WORKSPACE}/.docker-config"
        AWS_REGION = 'ap-south-1'
        EXPECTED_AWS_ACCOUNT_ID = '331220047086'
        ECR_REPOSITORY_PREFIX = 'careflow-dev'
    }

    stages {
        stage('Classify commit') {
            steps {
                script {
                    def commitAuthor = sh(
                        script: 'git log -1 --format=%an',
                        returnStdout: true
                    ).trim()
                    def changedFiles = sh(
                        script: 'git diff-tree --no-commit-id --name-only -r HEAD',
                        returnStdout: true
                    ).trim().readLines()

                    env.SKIP_CI = (
                        commitAuthor == 'CareFlow GitOps Bot' &&
                        changedFiles == ['kubernetes/helm/careflow/values-gitops.yaml']
                    ).toString()
                    if (env.SKIP_CI == 'true') {
                        echo 'Skipping build for the generated GitOps image-tag commit.'
                    }
                }
            }
        }

        stage('Prepare and validate') {
            when {
                expression { env.SKIP_CI != 'true' }
            }
            steps {
                script {
                    if (env.BRANCH_NAME != 'main') {
                        error('This AWS-enabled Jenkins pipeline is restricted to the trusted main branch.')
                    }
                    env.AWS_ACCOUNT_ID = sh(
                        script: 'aws sts get-caller-identity --query Account --output text',
                        returnStdout: true
                    ).trim()
                    if (env.AWS_ACCOUNT_ID != env.EXPECTED_AWS_ACCOUNT_ID) {
                        error("Jenkins agent AWS identity is not in the expected account ${env.EXPECTED_AWS_ACCOUNT_ID}.")
                    }
                    env.ECR_REGISTRY = "${env.AWS_ACCOUNT_ID}.dkr.ecr.${env.AWS_REGION}.amazonaws.com"
                    env.IMAGE_NAMESPACE = "${env.ECR_REGISTRY}/${env.ECR_REPOSITORY_PREFIX}"
                    def commitTag = sh(
                        script: 'git rev-parse --short=12 HEAD',
                        returnStdout: true
                    ).trim()
                    env.IMAGE_TAG = "${commitTag}-${env.BUILD_NUMBER}"
                }
                sh '''
                    set -eu
                    java -version
                    mvn -version
                    node --version
                    npm --version
                    docker compose version
                    aws --version
                    docker compose --env-file .env.example config --quiet
                '''
            }
        }

        stage('Backend tests') {
            when {
                expression { env.SKIP_CI != 'true' }
            }
            steps {
                sh '''
                    set -eu
                    set -a
                    . ./.env.example
                    set +a
                    export SPRING_DATASOURCE_PASSWORD="$CAREFLOW_DB_PASSWORD"
                    export CAREFLOW_AUTH_BOOTSTRAP_ADMIN_PASSWORD="$CAREFLOW_ADMIN_PASSWORD"

                    docker compose --env-file .env.example up -d --wait --wait-timeout 120 postgres

                    for service in api-gateway auth-service customer-service product-service order-service inventory-service purchasing-service billing-service pricing-service contract-service; do
                        echo "Verifying $service"
                        (cd "backend/$service" && mvn -B clean verify)
                    done
                '''
            }
        }

        stage('Frontend checks') {
            when {
                expression { env.SKIP_CI != 'true' }
            }
            steps {
                dir('frontend/careflow-web') {
                    sh '''
                        set -eu
                        npm ci
                        npm run lint
                        npm run build
                    '''
                }
            }
        }

        stage('Security scans') {
            when {
                expression { env.SKIP_CI != 'true' }
            }
            steps {
                sh 'sh security/scan-filesystem.sh'
            }
        }

        stage('Build container images') {
            when {
                expression { env.SKIP_CI != 'true' }
            }
            steps {
                script {
                    sh 'docker compose --env-file .env.example build'
                }
            }
        }

        stage('Scan container images') {
            when {
                expression { env.SKIP_CI != 'true' }
            }
            steps {
                sh 'sh security/scan-images.sh'
            }
        }

        stage('Compose smoke test') {
            when {
                expression { env.SKIP_CI != 'true' }
            }
            steps {
                sh '''
                    set -eu
                    docker compose --env-file .env.example up -d --wait --wait-timeout 900
                    curl --fail --silent http://127.0.0.1:5173/ > /dev/null
                    curl --fail --silent http://127.0.0.1:8080/actuator/health > /dev/null
                    set -a
                    . ./.env.example
                    set +a
                    curl --fail --silent --show-error \
                        --header 'Content-Type: application/json' \
                        --data "{\"username\":\"admin\",\"password\":\"$CAREFLOW_ADMIN_PASSWORD\"}" \
                        http://127.0.0.1:8080/api/v1/auth/login > /dev/null
                '''
            }
        }

        stage('Publish images') {
            when {
                allOf {
                    branch 'main'
                    expression { env.SKIP_CI != 'true' }
                }
            }
            steps {
                sh '''
                    set -eu
                    mkdir -p "$DOCKER_CONFIG"
                    aws ecr get-login-password --region "$AWS_REGION" |
                        docker login --username AWS --password-stdin "$ECR_REGISTRY"
                    docker compose --env-file .env.example push \
                        auth-service customer-service product-service order-service \
                        inventory-service purchasing-service billing-service pricing-service \
                        contract-service api-gateway frontend
                    docker logout "$ECR_REGISTRY"
                '''
            }
        }

        stage('Update GitOps deployment') {
            when {
                allOf {
                    branch 'main'
                    expression { env.SKIP_CI != 'true' }
                }
            }
            steps {
                script {
                    withCredentials([usernamePassword(
                        credentialsId: 'careflow-gitops-writer',
                        usernameVariable: 'GIT_USERNAME',
                        passwordVariable: 'GIT_TOKEN'
                    )]) {
                        sh '''
                            set -eu
                            set +x
                            : "${CAREFLOW_DATABASE_HOST:?Set CAREFLOW_DATABASE_HOST in Jenkins}"
                            : "${CAREFLOW_DATABASE_SECRET_ARN:?Set CAREFLOW_DATABASE_SECRET_ARN in Jenkins}"
                            : "${CAREFLOW_APPLICATION_SECRET_ARN:?Set CAREFLOW_APPLICATION_SECRET_ARN in Jenkins}"
                            case "${CAREFLOW_PROMETHEUS_ENABLED:-false}" in
                                true|false) ;;
                                *) echo "CAREFLOW_PROMETHEUS_ENABLED must be true or false" >&2; exit 1 ;;
                            esac

                            cat > kubernetes/helm/careflow/values-gitops.yaml <<EOF
image:
  registry: "$ECR_REGISTRY"
  repositoryPrefix: "$ECR_REPOSITORY_PREFIX"
  tag: "$IMAGE_TAG"
  pullPolicy: IfNotPresent
database:
  host: "$CAREFLOW_DATABASE_HOST"
  name: careflow_erp
  credentialsSecretArn: "$CAREFLOW_DATABASE_SECRET_ARN"
applicationSecretArn: "$CAREFLOW_APPLICATION_SECRET_ARN"
awsRegion: "$AWS_REGION"
monitoring:
  serviceMonitor:
    enabled: ${CAREFLOW_PROMETHEUS_ENABLED:-false}
EOF

                            git config user.name "CareFlow GitOps Bot"
                            git config user.email "careflow-gitops-bot@users.noreply.github.com"
                            git add kubernetes/helm/careflow/values-gitops.yaml
                            git commit -m "Update CareFlow image to ${IMAGE_TAG}"

                            auth_header="$(printf '%s:%s' "$GIT_USERNAME" "$GIT_TOKEN" | base64 | tr -d '\\n')"
                            git -c http.extraheader="AUTHORIZATION: basic $auth_header" push origin HEAD:main
                        '''
                    }
                }
            }
        }
    }

    post {
        always {
            script {
                def cleanupStatus = sh(
                    script: 'docker compose --env-file .env.example down --volumes --remove-orphans',
                    returnStatus: true
                )
                if (cleanupStatus != 0) {
                    echo 'Compose cleanup did not complete successfully.'
                    currentBuild.result = 'FAILURE'
                }
            }
            dir('.docker-config') {
                deleteDir()
            }
            dir('.trivy-cache') {
                deleteDir()
            }
        }
    }
}
