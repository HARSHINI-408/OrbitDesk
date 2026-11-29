# OrbitDesk

OrbitDesk is a JWT-secured support ticket REST API built with Java 21, Spring Boot, MongoDB, Docker, and Kubernetes.

## Features

- User registration and login
- BCrypt password hashing and signed JWT authentication
- Role-based access for `USER`, `AGENT`, and `ADMIN`
- Ticket creation, updates, assignment, comments, filtering, and deletion
- MongoDB persistence
- Docker Compose and Kubernetes manifests
- OpenAPI UI and health probes

## Run locally

Start MongoDB and the API:

```bash
docker compose up --build
```

The API is available at `http://localhost:8080`; Swagger UI is at `http://localhost:8080/swagger-ui/index.html`.

To run without Docker, start MongoDB on port 27017 and use:

```bash
./mvnw spring-boot:run
```

## API overview

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | Authenticate and receive a JWT |
| POST | `/api/tickets` | Create a ticket |
| GET | `/api/tickets` | List visible tickets |
| GET | `/api/tickets/{id}` | Get a ticket |
| PUT | `/api/tickets/{id}` | Update a ticket |
| POST | `/api/tickets/{id}/assign` | Assign a ticket |
| POST | `/api/tickets/{id}/comments` | Add a comment |
| DELETE | `/api/tickets/{id}` | Delete a ticket (`ADMIN` only) |

Send authenticated requests with `Authorization: Bearer <token>`.

## Kubernetes

Build an image, load it into Minikube, and apply the manifests:

```bash
docker build -t orbitdesk:latest .
minikube image load orbitdesk:latest
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/mongodb.yaml
kubectl apply -f k8s/deployment.yaml
minikube service orbitdesk
```