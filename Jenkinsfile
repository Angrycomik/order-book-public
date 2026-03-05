pipeline {
    agent any
    tools { maven 'maven' }
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Prepare Infrastructure') {
            steps {
                sh 'docker compose up -d postgres kafka'
                sh 'sleep 15'
            }
        }
        stage('Build, Test & Coverage') {
            steps {
                sh 'mvn clean org.openclover:clover-maven-plugin:setup verify org.openclover:clover-maven-plugin:aggregate org.openclover:clover-maven-plugin:clover -DskipTests=false'
            }
        }
        stage('Deploy') {
            steps {
                sh 'docker compose up --build -d order-service trading-engine'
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
