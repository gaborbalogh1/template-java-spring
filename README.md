# template-java-spring

Forge — Spring Boot 3 API starter (Java 21, Actuator, OpenAPI/Swagger, structured JSON
logging, JUnit 5, Docker, GitHub Actions CI, deploys to ECS Fargate).

## What's actually here

- `src/main/java/com/gabaltech/api/{Application,HelloController}.java` — the app:
  `GET /`, Actuator's `GET /actuator/health`, Swagger UI at `/swagger-ui/index.html`.
- `pom.xml` — spring-boot-starter-web/actuator, springdoc-openapi, targeting Java 21
  (matches the Dockerfile's `eclipse-temurin:21-*-alpine` base images). Builds to
  `target/app.jar`, matching `ENTRYPOINT ["java", "-jar", "app.jar"]`.
- `mvnw`/`mvnw.cmd`/`.mvn/wrapper/` — the real Maven Wrapper, generated with
  `mvn wrapper:wrapper` (not hand-written).
- `src/test/java/.../ApplicationTests.java` — real integration tests via
  `TestRestTemplate` against `/` and `/actuator/health`.
- `application.properties` — `server.port=8080`, Actuator health/info exposed, and
  Spring Boot's built-in structured logging (`logging.structured.format.console=ecs`) --
  no extra logging dependency needed, this shipped in Spring Boot 3.4.
- `infrastructure/` — Terraform using Gabaltech's `terraform-aws-ecs` module. Deploys
  into an *existing* cluster/VPC, same pattern as `template-aspnet-api`.

## Run locally

```bash
./mvnw test                 # 3 real tests, no mocking of the HTTP layer
./mvnw spring-boot:run       # http://localhost:8080

docker build -t spring-demo .
docker run -p 8080:8080 -e SERVICE_NAME=spring-demo spring-demo
curl localhost:8080/                    # {"service":"spring-demo","version":"1.0.0"}
curl localhost:8080/actuator/health     # {"status":"UP"}
curl localhost:8080/v3/api-docs
```

## Deploy via CI

Trigger the `Deploy` workflow with `service_name` and the five ECS inputs (`cluster_arn`,
`vpc_id`, `subnet_ids`, `security_group_ids`, `ecr_repository_url`) — all required, since
this template deploys into infrastructure you already have rather than provisioning its
own. Requires `AWS_ACCESS_KEY_ID`/`AWS_SECRET_ACCESS_KEY` repo secrets.

## Note on Java version

There's deliberately no "pick Java 17 or 21 at deploy time" option. The target version is
baked into `pom.xml`'s `<java.version>` and the Dockerfile's base image tags at build
time — a deploy-time parameter that doesn't also change those wouldn't do anything, so
this template doesn't pretend to offer one. Bump both together if you want Java 17.
