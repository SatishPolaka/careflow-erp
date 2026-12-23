pipeline {
    agent { label 'careflow-linux-docker' }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        COMPOSE_PROJECT_NAME = "careflow-ci-${BUILD_NUMBER}-${EXECUTOR_NUMBER}"
        DOCKER_CONFIG = "${WORKSPACE}/.docker-config"
        IMAGE_NAMESPACE = 'satishpolaka'
    }

    stages {
        stage('Prepare and validate') {
            steps {
                script {
                    def jobSlug = env.JOB_NAME.toLowerCase().replaceAll(/[^a-z0-9_-]/, '-')
                    if (jobSlug.length() > 35) {
                        jobSlug = jobSlug.take(35)
                    }
                    env.COMPOSE_PROJECT_NAME = "careflow-ci-${jobSlug}-${env.BUILD_NUMBER}"
                    env.IMAGE_TAG = sh(
                        script: 'git rev-parse --short=12 HEAD',
                        returnStdout: true
                    ).trim()
                }
                sh '''
                    set -eu
                    java -version
                    mvn -version
                    node --version
                    npm --version
                    docker compose version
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
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKERHUB_USERNAME',
                        passwordVariable: 'DOCKERHUB_TOKEN'
                    )
                ]) {
                    sh '''
                        set -eu
                        mkdir -p "$DOCKER_CONFIG"
                        printf '%s' "$DOCKERHUB_TOKEN" | docker login --username "$DOCKERHUB_USERNAME" --password-stdin
                        docker compose --env-file .env.example push \
                            auth-service customer-service product-service order-service \
                            inventory-service purchasing-service billing-service pricing-service \
                            contract-service api-gateway frontend
                        docker logout
                    '''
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
        }
    }
}
