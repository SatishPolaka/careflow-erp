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
        EKS_CLUSTER_NAME = 'careflow-dev-eks'
        EKS_NAMESPACE = 'careflow-dev'
        ECR_REPOSITORY_PREFIX = 'careflow-dev'
    }

    stages {
        stage('Prepare and validate') {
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
                    kubectl version --client
                    helm version
                    docker compose --env-file .env.example config --quiet
                '''
            }
        }

        stage('Backend tests') {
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

        stage('Build container images') {
            steps {
                script {
                    sh 'docker compose --env-file .env.example build'
                }
            }
        }

        stage('Compose smoke test') {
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
                branch 'main'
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

        stage('Deploy to EKS') {
            when {
                branch 'main'
            }
            steps {
                sh '''
                    set -eu
                    : "${CAREFLOW_DATABASE_HOST:?Set CAREFLOW_DATABASE_HOST in Jenkins}"
                    : "${CAREFLOW_DATABASE_SECRET_ARN:?Set CAREFLOW_DATABASE_SECRET_ARN in Jenkins}"
                    : "${CAREFLOW_APPLICATION_SECRET_ARN:?Set CAREFLOW_APPLICATION_SECRET_ARN in Jenkins}"

                    export KUBECONFIG="$WORKSPACE/.kube/config"
                    mkdir -p "$(dirname "$KUBECONFIG")"
                    aws eks update-kubeconfig \
                        --region "$AWS_REGION" \
                        --name "$EKS_CLUSTER_NAME" \
                        --alias "$EKS_CLUSTER_NAME"

                    helm upgrade --install careflow ./kubernetes/helm/careflow \
                        --namespace "$EKS_NAMESPACE" \
                        --create-namespace \
                        --set-string image.registry="$ECR_REGISTRY" \
                        --set-string image.tag="$IMAGE_TAG" \
                        --set-string database.host="$CAREFLOW_DATABASE_HOST" \
                        --set-string database.credentialsSecretArn="$CAREFLOW_DATABASE_SECRET_ARN" \
                        --set-string applicationSecretArn="$CAREFLOW_APPLICATION_SECRET_ARN" \
                        --wait \
                        --timeout 20m

                    kubectl wait \
                        --for=condition=Available deployments \
                        --all \
                        --namespace "$EKS_NAMESPACE" \
                        --timeout=20m
                    kubectl get pods --namespace "$EKS_NAMESPACE"
                '''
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
            dir('.kube') {
                deleteDir()
            }
        }
    }
}
