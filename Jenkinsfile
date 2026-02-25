pipeline {
    agent any
    tools {
        maven 'maven'
    }
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Build & Test') {
            steps {
                sh 'mvn clean package'
            }
        }
        stage('Docker Deploy') {
            steps {
                echo 'Deploying via Docker Compose...'
                sh 'docker-compose up --build -d'
            }
        }
    }
}