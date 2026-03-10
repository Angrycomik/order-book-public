pipeline {
    agent any
    tools { maven 'maven' }
    environment {
        MAVEN_OPTS = "-Xms256m -Xmx512m"
    }
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Prepare Infrastructure for Tests') {
            steps {
                sh 'docker compose up -d kafka'
                sh 'sleep 15'
            }
        }
        stage('Test & Coverage') {
            steps {
                sh 'mvn clean org.openclover:clover-maven-plugin:setup verify org.openclover:clover-maven-plugin:aggregate org.openclover:clover-maven-plugin:clover -DskipTests=false org.openclover:clover-maven-plugin:check -Dclover.targetPercentage=50%'
            }
        }
        stage('Cleanup Test Infrastructure') {
            steps {
                sh 'docker compose down'
            }
        }
        stage('SonarCloud Analysis') {
            environment {
                SONAR_TOKEN = credentials('SONAR_TOKEN')
            }
            steps {
                sh 'mvn verify sonar:sonar \
                    -Dsonar.projectKey=Angrycomik_order-book \
                    -Dsonar.host.url=https://sonarcloud.io \
                    -Dsonar.token=${SONAR_TOKEN} \
                    -DskipTests'
            }
        }
        stage("Build Without Clover") {
            steps {
                sh 'mkdir -p clover-backup && cp -r target/site/clover/* clover-backup/ || true'

                sh 'mvn clean package -DskipTests'

                sh 'mkdir -p target/site/clover && cp -r clover-backup/* target/site/clover/ || true'
            }
        }
        stage('Build & Push Images') {
            steps {
                script {
                    withCredentials([usernamePassword(credentialsId: 'docker-hub-login', usernameVariable: 'DUSER', passwordVariable: 'DPASS')]) {
                        sh "echo \$DPASS | docker login -u \$DUSER --password-stdin"
                    }

                    sh "docker build -t angrycomik/order-service:latest ./order-service"
                    sh "docker build -t angrycomik/trading-engine:latest ./trading-engine"
                    sh 'docker build -t angrycomik/api-gateway:latest ./api-gateway'
                    sh 'docker build -t angrycomik/auth-service:latest ./auth-service'

                    sh "docker push angrycomik/order-service:latest"
                    sh "docker push angrycomik/trading-engine:latest"
                    sh 'docker push angrycomik/api-gateway:latest'
                    sh 'docker push angrycomik/auth-service:latest'
                }
            }
        }
        stage('Deploy to K8s') {
            steps {
                dir('k8s-manifests') {
                    sh 'kubectl apply -f postgres-k8s.yaml'
                    sh 'kubectl apply -f kafka-k8s.yaml'
                    sh 'kubectl apply -f apps-k8s.yaml'

                    sh 'kubectl rollout restart deployment/api-gateway'
                    sh 'kubectl rollout restart deployment/auth-service'
                    sh 'kubectl rollout restart deployment/order-service'
                    sh 'kubectl rollout restart deployment/trading-engine'
                }
            }
        }
        stage('Deploy Monitoring') {
            steps {
                script {
                    sh 'helm repo add prometheus-community https://prometheus-community.github.io/helm-charts'
                    sh 'helm repo add grafana https://grafana.github.io/helm-charts'
                    sh 'helm repo update'

                    sh 'helm upgrade --install prometheus prometheus-community/prometheus -f monitoring/prom-config.yaml'

                    sh 'helm upgrade --install grafana grafana/grafana -f monitoring/grafana-config.yaml'
                }
            }
        }
    }
    post {
        always {
            clover(
                cloverReportDir: 'target/site/clover',
                cloverReportFileName: 'clover.xml',
                healthyTarget: [methodCoverage: 70, statementCoverage: 70, conditionalCoverage: 70],
                unhealthyTarget: [methodCoverage: 50, statementCoverage: 50, conditionalCoverage: 50],
                failingTarget: [methodCoverage: 0, statementCoverage: 0, conditionalCoverage: 0]
            )

            publishHTML([
                allowMissing: false,
                alwaysLinkToLastBuild: true,
                keepAll: true,
                reportDir: 'target/site/clover',
                reportFiles: 'index.html',
                reportName: 'OpenClover Full Report'
            ])
        }
    }
}