# harness-demo-api

A small Spring Boot REST API, built, tested and deployed to Kubernetes by a Harness pipeline.

The application is deliberately simple: the point of this repository is the path from a commit to a running deployment.

## Tech stack

- Java 21 and Spring Boot
- Maven
- Docker (`eclipse-temurin:21-jre`)
- Kubernetes
- Harness CI/CD

## API

The application listens on port `8080`.

| Method | Path | Response |
|---|---|---|
| GET | `/hello` | `Hello` |
| GET | `/time` | Current date and time, as JSON |
| GET | `/health` | `I'm healthy`, used by the Kubernetes readiness probe |

Example response for `/time`:

```json
{
  "datetime": "2026-12-19T08:56:12+01:00",
  "date": "2026-12-19",
  "time": "08:56:12",
  "timezone": "Europe/Paris"
}
```

The time zone is the one of the machine running the application. The Docker image sets it to `Europe/Paris`.

## Run locally

Requirements: JDK 21 and Maven.

```bash
mvn spring-boot:run
```

Then, in another terminal:

```bash
curl localhost:8080/hello
curl localhost:8080/time
curl localhost:8080/health
```

## Run the tests

```bash
mvn test
```

The tests use a fixed clock, so the result of `/time` is always predictable.

## Run with Docker

The image copies the JAR built by Maven, so package the application first:

```bash
mvn clean package
docker build -t harness-demo-api .
docker run --rm -p 8080:8080 harness-demo-api
```

## Project structure

```text
.
├── src/main/java/com/harnessdemo/
│   ├── LabController.java    # REST endpoints
│   ├── ClockConfig.java      # Clock bean, replaced by a fixed clock in tests
│   └── TimeResponse.java     # JSON response of /time
├── src/test/java/            # Unit tests
├── k8s/
│   ├── deployment.yaml       # 4 replicas, readiness probe, resource limits
│   └── service.yaml          # Port 80 to container port 8080
├── values.yaml               # Image injected into the manifests
├── Dockerfile
└── pom.xml
```

## CI/CD pipeline

Every push to `main` starts the Harness pipeline through a GitHub webhook.

1. **Build**: package the application with Maven.
2. **Unit tests**: run the tests. A failure stops the pipeline.
3. **Build and push**: build the Docker image and push it to Docker Hub as `alaarf/harness-demo-api:<execution number>`.
4. **Set image tag**: write the execution number into `values.yaml`.
5. **Canary deploy**: start the new version on a limited number of pods.
6. **Canary delete**: remove the canary pods.
7. **Rolling deploy**: roll the new version out to all replicas.

If a deployment step fails, Harness rolls the deployment back.

The pipeline steps run as pods in the Kubernetes cluster. The Harness Delegate, installed in the same cluster, only makes outbound connections to Harness.

### Image tag

`values.yaml` contains a placeholder:

```yaml
image: alaarf/harness-demo-api:IMAGE_TAG
```

The pipeline replaces `IMAGE_TAG` with its own execution number, so the deployed image is always the one built and tested in the same run. The file in Git is never modified.

For this reason, the manifests in `k8s/` are not meant to be applied directly with `kubectl apply`.

## Check the deployment

```bash
kubectl get pods -n harness-demo-pre
kubectl port-forward -n harness-demo-pre svc/harness-demo-api 8081:80
```

Then, in another terminal:

```bash
curl localhost:8081/hello
```

To see which image is running:

```bash
kubectl get deploy harness-demo-api -n harness-demo-pre \
  -o jsonpath='{.spec.template.spec.containers[0].image}{"\n"}'
```
