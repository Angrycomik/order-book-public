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
                sh 'sleep 10'
            }
        }
        stage('Build & Test') {
            steps {
                sh 'mvn clean package'
            }
        }
        stage('Deploy') {
            steps {
                sh 'docker compose up --build -d order-service trading-engine'
            }
        }
    }
}