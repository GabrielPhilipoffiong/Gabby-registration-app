# 📦 Spring Boot Registration App — WAR on Tomcat 10 + Kubernetes

A production-style Spring Boot application packaged as a **WAR file**, deployed on
**Apache Tomcat 10**, backed by **PostgreSQL**, and ready for **Kubernetes (kubeadm)**.

---

## 📁 Project Structure

```
spring-registration-app/
├── Dockerfile                          ← Multi-stage build (Maven → Tomcat)
├── docker-compose.yml                  ← Local dev stack
├── init.sql                            ← PostgreSQL schema
├── pom.xml                             ← WAR packaging, finalName=ROOT
├── k8s/
│   ├── app-deployment.yaml             ← App Deployment + Service
│   └── postgres-deployment.yaml        ← PostgreSQL + PVC + Secret + Service
└── src/
    └── main/
        ├── java/com/devops/registration/
        │   ├── RegistrationApplication.java    ← Main class (extends SpringBootServletInitializer)
        │   ├── controller/
        │   │   └── RegistrationController.java
        │   ├── entity/
        │   │   └── Applicant.java
        │   └── repository/
        │       └── ApplicantRepository.java
        └── resources/
            ├── application.properties
            └── templates/
                └── register.html               ← Thymeleaf form
```

---

## 🐳 Docker — Build & Run

### 1. Build the image (no Maven needed locally)
```bash
docker build -t registration-app:latest .
```
> The multi-stage Dockerfile runs Maven inside the builder container.
> Only the compiled WAR ends up in the final Tomcat image.

### 2a. Run with Docker Compose (recommended for local dev)
```bash
docker compose up --build
```
App available at: **http://localhost:8080/**

### 2b. Run standalone (requires a running PostgreSQL)
```bash
# Start PostgreSQL
docker run -d \
  --name postgres-service \
  -e POSTGRES_DB=registrationdb \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres123 \
  -p 5432:5432 \
  postgres:15

# Run the app (linked to postgres network)
docker run -d \
  --name registration-app \
  --link postgres-service:postgres-service \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-service:5432/registrationdb \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres123 \
  registration-app:latest
```

---

## ☸️ Kubernetes — Deploy on kubeadm

### Prerequisites
- kubeadm cluster running
- `kubectl` configured
- Image pushed to a registry (or loaded locally)

### Load image to cluster nodes (if no registry)
```bash
# Save and copy to each node
docker save registration-app:latest | ssh user@worker-node "docker load"
```

### Deploy PostgreSQL first
```bash
kubectl apply -f k8s/postgres-deployment.yaml

# Wait for it to be ready
kubectl rollout status deployment/postgres
```

### Deploy the application
```bash
kubectl apply -f k8s/app-deployment.yaml

kubectl rollout status deployment/registration-app
```

### Verify everything is running
```bash
kubectl get pods
kubectl get services
kubectl logs -l app=registration-app
```

### Access the app
```bash
# Port-forward for quick testing
kubectl port-forward service/registration-service 8080:80

# Then open: http://localhost:8080/
```

> For production access, change `type: ClusterIP` to `NodePort` or set up an
> Ingress controller (nginx-ingress is a good choice for kubeadm).

---

## 🔑 Key Design Decisions

| Decision | Reason |
|---|---|
| `<packaging>war</packaging>` | Deploys on external Tomcat, not as fat JAR |
| `spring-boot-starter-tomcat` marked `provided` | Prevents embedded Tomcat from conflicting with Tomcat 10 |
| `extends SpringBootServletInitializer` | Allows Tomcat to bootstrap the Spring context |
| `<finalName>ROOT</finalName>` | WAR name is fixed as `ROOT.war` → app runs at `/` not `/registration-1.0.0/` |
| `tomcat:10.1-jdk17` | Jakarta EE 10 compatible; required for Spring Boot 3.x |
| `postgres-service` as hostname | Matches the Kubernetes Service name for zero-config DNS |

---

## 🔒 Production Hardening (next steps)

1. **Externalize secrets** — use Kubernetes Secrets + env vars (already wired in the YAML)
2. **Use `ddl-auto=validate`** — run migrations with Flyway or Liquibase
3. **Add Ingress** — expose via nginx-ingress instead of NodePort
4. **Set resource limits** — already defined in `app-deployment.yaml`
5. **Add readiness/liveness probes** — already defined in `app-deployment.yaml`
6. **Use a private registry** — push to Docker Hub, GHCR, or a self-hosted Harbor
