# Microservices Order Book System


## Overview
Java Spring Boot event-driven **Order Book Trading System** built with a microservices architecture. The system allows user for a real-time order matching, user authentication via JWTs, and live data broadcasting via WebSockets. The application features full CI/CD pipeline, with Jenkins, Code Coverage analysis, K8S, Prometheus, Grafana and SonarQube. The application is deployed on AWS EC2 instance and Vercel platform.    

## 🏗️ System Architecture
The platform consists of specialized microservices interacting through synchronous (REST) and asynchronous (Kafka) communication.

###  Core Services
* **API Gateway**: Application entry point. Handles routing, global CORS configuration, and JWT validation.
* **Auth Service**: Manages user-related processes. Issues JWTs signed with RSA private keys and exposes a **JWKS** (JSON Web Key Set) endpoint for public key distribution.
* **Order Service**: Manages the lifecycle of orders and trading history. Broadcasts real-time updates to the frontend via **WebSockets (STOMP/SockJS)**.
* **Trading Engine**: The core matching logic. It consumes order events from Kafka, matches buy/sell requests, and produces trade reports.
* **Shared Common**: A library containing shared DTOs, Enums, and Kafka event models used across all backend services.
* **Frontend**: Dashboard built with **Next.js**, providing real-time order book visualization.
---

## 🛠 Tech Stack
| Component                | Technologies                                                  |
|:-------------------------|:--------------------------------------------------------------|
| **Backend**              | Java 21, Spring Boot 4, Spring Cloud Gateway, Spring Security |
| **Database**             | PostgreSQL                                                    |
| **Messaging**            | Apache Kafka                                                  |
| **Frontend**             | Next.js, React, Tailwind CSS, SockJS, Stomp                   |
| **Infrastructure**       | Docker, Kubernetes, Helm                                      |
| **DevOps**               | Jenkins, OpenClover (Coverage), SonarCloud                    |
| **Observability**        | Prometheus, Grafana                                           |
| **Cloud Infrastructure** | AWS, Vercel                                                   | 

## 🚀 Deployment

### Local
To spin up the required infrastructure, use the provided Docker Compose file:
```bash
docker-compose up -d kafka
```

You would also need PostgreSQL DB running on 5432.

### Kubernetes (Production)
The system is ready for K8s deployment with defined resource limits (CPU/Memory) and auto-restart policies. The system is optimized to run on 8 GB of RAM, consuming around 6 GB when deployed.
Used instance type: m7i-flex.large.

```bash
# Apply infrastructure (DB/Kafka)
kubectl apply -f k8s-manifests/postgres-k8s.yaml
kubectl apply -f k8s-manifests/kafka-k8s.yaml

# Apply applications
kubectl apply -f k8s-manifests/apps-k8s.yaml
```

## ♾️ CI/CD Pipeline
The project uses a Jenkins Pipeline:

 - **Prepare**: Starts Kafka for integration testing. Uses H2 database for testing. 
 - **Test**: Runs Maven verify with OpenClover for code coverage.
 - **Analyze**: Pushes results to SonarCloud.
 - **Build**: Compiles Docker images.
 - **Deploy**: Performs a rollout restart on the K8s cluster and updates Grafana/Prometheus via Helm.