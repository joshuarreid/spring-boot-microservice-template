# Spring Boot Microservice Template – Setup & Environment Instructions

## 1. Prerequisites

- **Java 17+** (JDK)
- **Maven 3.8+**
- **MySQL 8.x** (or compatible instance)
- (Optional) **Docker** for containerization

---

## 2. Clone the Repository

```bash
git clone https://github.com/your-org/spring-boot-microservice-template.git
cd spring-boot-microservice-template
```

---

## 3. Create the Database

Use your MySQL client to create the database:
```sql
CREATE DATABASE your_database_name CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
> Replace `your_database_name` with your actual schema name.

---

## 4. Add Environment Variables

Set the following environment variables (recommended: in a `.env` file at the project root):

```
DB_PASSWORD=password
DB_URL=jdbc:mysql://url:port/database?sslmode=require
DB_USERNAME=sampleaccount
PORT=8081
```
- `DB_URL`: Use your actual host, port, and database name. Example:
  ```
  DB_URL=jdbc:mysql://digital-ocean-cluster-do-user-00000-0.a.db.ondigitalocean.com:10000/sampleDatabase?sslmode=require
  ```
- `DB_USERNAME` and `DB_PASSWORD`: Your database credentials.
- `PORT`: The port your Spring Boot app will run on.

- **IntelliJ IDEA:**  
  Go to Run Configuration > Environment variables, add each as a new variable.

---

## 5. Update application.properties

Your `src/main/resources/application.properties` should have:
```
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
server.port=${PORT:8080}
```

---

## 6. Renaming & Customization

When using the template for a new microservice, follow these steps to fully customize it:

### **A. Package Names**
- Change all occurrences of `com.example.template` to your own package structure, e.g., `com.yourorg.yourservice`.
- Update the directory structure under `src/main/java` to match your package name.

### **B. Entity & Class Names**
- Rename `SampleEntity.java` to match your domain model, e.g., `Order.java` or `Transaction.java`.
- Update all references to the entity name in controllers, services, repositories, tests, and documentation.

### **C. Controller, Service, and Repository Classes**
- Rename `SampleController.java`, `SampleService.java`, and `SampleRepository.java` to reflect your new entity.

### **D. Endpoints**
- Update API endpoints in `SampleController` to match your domain, e.g., `/api/orders` or `/api/transactions`.

### **E. Configuration Values**
- Change `spring.application.name` in `application.properties` to your new service name.
- Update any placeholder values in documentation, scripts, and Dockerfile.

### **F. README & Docs**
- Update all references in `README.md`, setup instructions, and architecture docs to reflect the new project/domain.
- Add examples relevant to your use case.

### **G. Template Placeholders**
- If you see placeholders like `{{PROJECT_NAME}}`, replace them with your actual project name.

### **H. Test Classes**
- Rename and update test files in `src/test/java` to match your new package and entity names.

---

## 7. Update the Dockerfile After Renaming

When you change the Maven `<artifactId>` or rename your service, you **must update the Dockerfile's JAR copy command** to match the new build output.  
**For example:**
- If your `pom.xml` uses `<artifactId>my-service</artifactId>`, your packaged JAR will be `my-service-0.0.1-SNAPSHOT.jar`.
- Update your Dockerfile's copy command:

```dockerfile
COPY --from=build /app/target/my-service-0.0.1-SNAPSHOT.jar app.jar
```

- Update any default environment variable values in the Dockerfile as needed (e.g., `DB_URL`, `DB_USERNAME`, etc.).

**Checklist for Dockerfile changes:**
- Update JAR file name in `COPY` command to match your Maven artifact and version.
- Optionally update default environment variables (`ENV` lines) to match your new service context.
- Confirm that `ENTRYPOINT ["java", "-jar", "app.jar"]` is correct.

**After changing your Dockerfile:**
- Rebuild your Docker image with:
  ```bash
  docker build -t my-service .
  ```

---

## 8. Build & Run the Application

### Using Maven
```bash
mvn clean package
java -jar target/<your-artifact-name>-0.0.1-SNAPSHOT.jar
```

### With Docker (optional)
```bash
docker build -t <your-artifact-name> .
docker run --env-file .env -p 8081:8081 <your-artifact-name>
```

---

## 9. Verify & Access the API

- Check logs for database connection and startup info.
- Visit: [http://localhost:8081/actuator/health](http://localhost:8081/actuator/health) for a health check.
- API endpoints are available at `/api/...`

---

## 10. Logging & Error Handling

- All logs use SLF4J/Logback and include method entry, variable values, errors, and transaction IDs.
- Errors are returned in standardized JSON format with details and transaction IDs.

---

## 11. Common Issues & Troubleshooting

- **Connection errors:** Check `DB_URL`, username, password, and database name.
- **Port already in use:** Change `PORT` variable.
- **Schema errors:** Confirm you ran the schema SQL before starting the app.
- **Environment variables not loaded:** Double-check your .env or IDE run config.

---

## 12. Final Steps

- Test endpoints using `curl`, Postman, or integration tests.
- Monitor logs for errors and verify transaction ID propagation.
- Update documentation and configuration as your project evolves.

---

**Summary:**  
Renaming your template requires updating code, docs, and the Dockerfile JAR copy command to match your new artifact name. This ensures a smooth build and deployment process for your new microservice.
