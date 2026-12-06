# 🎓 College Event Management System

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?style=for-the-badge&logo=springboot)
![Java](https://img.shields.io/badge/Java-17%2F21-orange?style=for-the-badge&logo=java)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?style=for-the-badge&logo=apache-maven)
![Docker](https://img.shields.io/badge/Docker-Multi--Container-2496ED?style=for-the-badge&logo=docker)
![Kubernetes](https://img.shields.io/badge/Kubernetes-Ready-326CE5?style=for-the-badge&logo=kubernetes)
![Jenkins](https://img.shields.io/badge/Jenkins-CI%2FCD-D24939?style=for-the-badge&logo=jenkins)
![SQLite](https://img.shields.io/badge/SQLite-3.46-003B57?style=for-the-badge&logo=sqlite)

> A full-stack **College Event Management System** cleanly separated into a **Spring Boot REST API backend** (`backend/`), an **Nginx-served Single Page Application frontend** (`frontend/`), **Docker & Docker Compose** containers, **Kubernetes manifests** (`k8s/`), and a **Jenkins CI/CD pipeline** (`Jenkinsfile`).

---

## ✨ Features

| # | Feature | Endpoint |
|---|---------|----------|
| 1 | 📅 **Create & Delete Events** — name, date, venue & capacity | `POST /api/events`, `DELETE /api/events/{id}` |
| 2 | 📋 **List Events & Live Registration Counts** | `GET /api/events` |
| 3 | 📊 **Event Capacity Tracking** — total / registered / remaining | `GET /api/events/{id}/capacity` |
| 4 | 👥 **Student Directory** — add & list students with duplicate-email check | `GET/POST /api/students` |
| 5 | ✍️ **Register Students** — duplicate registration & capacity guard | `POST /api/registrations` |
| 6 | 🔍 **View / Filter Participants & Cancel Registration** | `GET /api/registrations?eventId=X`, `DELETE /api/registrations/{id}` |
| 7 | 📈 **Dashboard Statistics** — aggregate counts & 5 recent events | `GET /api/dashboard` |
| 8 | 🩺 **Health & Kubernetes Probes** — Spring Boot Actuator | `GET /actuator/health/liveness`, `/readiness` |

---

## 📁 Project Structure (Separated Frontend & Backend)

```text
Event_management/
├── backend/                                 # Spring Boot 3.3 REST API + JPA + SQLite
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       ├── main/
│       │   ├── java/com/eventmgmt/
│       │   │   ├── EventManagementApplication.java
│       │   │   ├── config/WebConfig.java
│       │   │   ├── controller/
│       │   │   │   ├── EventController.java
│       │   │   │   ├── StudentController.java
│       │   │   │   ├── RegistrationController.java
│       │   │   │   └── DashboardController.java
│       │   │   ├── service/EventManagementService.java
│       │   │   ├── repository/
│       │   │   │   ├── EventRepository.java
│       │   │   │   ├── StudentRepository.java
│       │   │   │   └── RegistrationRepository.java
│       │   │   ├── model/
│       │   │   │   ├── Event.java
│       │   │   │   ├── Student.java
│       │   │   │   └── Registration.java
│       │   │   ├── dto/
│       │   │   └── exception/
│       │   └── resources/
│       │       ├── application.properties
│       │       └── schema.sql
│       └── test/
│           ├── java/com/eventmgmt/EventManagementTests.java
│           └── resources/application-test.properties
│
├── frontend/                                # Standalone Static UI + Nginx Reverse Proxy
│   ├── index.html
│   ├── css/styles.css
│   ├── js/
│   │   ├── config.js                        # Dev points to :8081/api; container uses /api
│   │   └── app.js
│   ├── nginx.conf.template                  # Serves static files & proxies /api -> backend
│   └── Dockerfile
│
├── k8s/                                     # Kubernetes Manifests
│   ├── 00-namespace.yaml                    # Dedicated `event-management` namespace
│   ├── 01-configmap.yaml                    # Environment configuration
│   ├── 02-pvc.yaml                          # 1Gi PersistentVolumeClaim for SQLite DB
│   ├── 03-backend-deployment.yaml           # Spring Boot Deployment + Actuator probes
│   ├── 04-backend-service.yaml              # ClusterIP Service (`backend-service:8081`)
│   ├── 05-frontend-deployment.yaml          # Nginx Frontend Deployment (2 replicas)
│   ├── 06-frontend-service.yaml             # LoadBalancer Service (port 30081)
│   └── 07-ingress.yaml                      # Ingress routing `/` and `/api`
│
├── COMPLETE_PROJECT_GUIDE.docx              # Complete end-to-end technical textbook
├── docker-compose.yml                       # Multi-container orchestration (frontend + backend)
├── Jenkinsfile                              # Declarative CI/CD pipeline
└── README.md
```

---

## 🚀 How to Run

### Option 1: Run Locally Without Docker (Dev Mode)

1. **Start the Spring Boot Backend** (runs on Port **8081** to avoid Jenkins on 8080):
   ```powershell
   cd backend
   mvn test
   mvn spring-boot:run
   ```
   Or build and run the executable JAR:
   ```powershell
   mvn -f backend/pom.xml clean package
   java -jar backend/target/event-management-backend-1.0.0.jar
   ```
2. **Launch the Frontend**:
   Open `frontend/index.html` using VS Code **Live Server**, or run a simple static server:
   ```powershell
   cd frontend
   python -m http.server 3000
   ```
   Then open **`http://localhost:3000`** (frontend automatically talks to Spring Boot on `http://localhost:8081/api`).

---

### Option 2: Run Separated Containers with Docker Compose

Build and start both `backend` (Port `8081`) and `frontend` Nginx (Port `3000`):

```powershell
docker compose up -d --build
```

* **Frontend UI**: `http://localhost:3000`
* **Backend API**: `http://localhost:8081/api/events`
* **Health Check**: `http://localhost:8081/actuator/health`

Stop containers:
```powershell
docker compose down
```

---

### Option 3: Deploy to Kubernetes (`k8s/`)

1. **Ensure a local Kubernetes cluster is enabled** (e.g., Docker Desktop → Settings → Kubernetes → Enable Kubernetes, or Minikube / Kind).
2. **Build the two Docker images locally**:
   ```powershell
   docker build -t event-management-backend:1.0.0 ./backend
   docker build -t event-management-frontend:1.0.0 ./frontend
   ```
   *(If using Minikube, run `minikube image load event-management-backend:1.0.0` and `minikube image load event-management-frontend:1.0.0`; if using Kind, run `kind load docker-image ...`)*
3. **Apply all Kubernetes manifests in order**:
   ```powershell
   kubectl apply -f k8s/
   ```
4. **Verify pods and services**:
   ```powershell
   kubectl get all -n event-management
   kubectl get pvc -n event-management
   ```
5. **Access the Application**:
   * **LoadBalancer (Browser URL)**: `http://localhost:30081`
   * **Port-forward (if NodePort/LoadBalancer isn't directly routed)**:
     ```powershell
     kubectl port-forward svc/frontend-service 3000:30081 -n event-management
     ```

Clean up Kubernetes resources:
```powershell
kubectl delete -f k8s/
```

---

## 📡 API Endpoints

| Resource | Method | Endpoint | Description |
|----------|--------|----------|-------------|
| Events | `GET` | `/api/events` | List all events with active registration counts |
| Events | `GET` | `/api/events/{id}` | Get single event details |
| Events | `GET` | `/api/events/{id}/capacity` | Total, registered & remaining capacity |
| Events | `POST` | `/api/events` | Create event (`name`, `date`, `venue`, `capacity`) |
| Events | `DELETE` | `/api/events/{id}` | Delete event and its registrations |
| Students | `GET` | `/api/students` | List all students |
| Students | `POST` | `/api/students` | Add student (`name`, `email`) |
| Registrations | `GET` | `/api/registrations` | List all registrations (optional `?eventId=X`) |
| Registrations | `POST` | `/api/registrations` | Register student (validates duplicates & capacity) |
| Registrations | `DELETE` | `/api/registrations/{id}` | Soft-cancel registration (`status='cancelled'`) |
| Dashboard | `GET` | `/api/dashboard` | Total events, students, active registrations & 5 recent events |
| Actuator | `GET` | `/actuator/health` | Spring Boot & Kubernetes liveness/readiness health |

---

## 🔧 Jenkins CI/CD Pipeline

The root [Jenkinsfile](Jenkinsfile) executes:
```text
Checkout ──► Build Backend ──► Test Backend ──► Package Spring Boot JAR ──► Archive Artifacts ──► Docker Build ──► Deploy to Kubernetes
```
