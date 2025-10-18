# Sample cURL Commands for Spring Boot Microservice Template

## 1. Create a Sample Entity

```bash
curl -X POST http://localhost:8081/api/samples \
  -H "Content-Type: application/json" \
  -H "X-Transaction-ID: test-create-001" \
  -d '{
    "name": "Test Sample",
    "description": "A sample entity for curl testing.",
    "value": 123.45,
    "category": "Demo",
    "type": "Example",
    "createdDate": "2025-10-18",
    "status": "Active"
  }'
```

---

## 2. Get All Sample Entities (with filters)

```bash
curl -X GET "http://localhost:8081/api/samples?category=Demo&type=Example" \
  -H "X-Transaction-ID: test-list-001"
```

---

## 3. Get a Single Sample Entity by ID

```bash
curl -X GET http://localhost:8081/api/samples/1 \
  -H "X-Transaction-ID: test-get-001"
```

---

## 4. Update a Sample Entity

```bash
curl -X PUT http://localhost:8081/api/samples/1 \
  -H "Content-Type: application/json" \
  -H "X-Transaction-ID: test-update-001" \
  -d '{
    "name": "Updated Sample",
    "description": "This sample entity has been updated.",
    "value": 150.00,
    "category": "Demo",
    "type": "Example",
    "createdDate": "2025-10-18",
    "status": "Inactive"
  }'
```

---

## 5. Delete a Sample Entity

```bash
curl -X DELETE http://localhost:8081/api/samples/1 \
  -H "X-Transaction-ID: test-delete-001"
```

---

## 6. Bulk Upload Samples via CSV (multipart)

```bash
curl -X POST http://localhost:8081/api/samples/upload \
  -H "X-Transaction-ID: test-upload-001" \
  -F "file=@/path/to/your/samples.csv" \
  -F "category=Demo"
```

---

## 7. Delete All Samples

```bash
curl -X DELETE http://localhost:8081/api/samples \
  -H "X-Transaction-ID: test-delete-all-001"
```

---

## 8. Health Check Endpoint (Actuator)

```bash
curl -X GET http://localhost:8081/actuator/health
```

---

**How logging is applied:**
- Each request includes a unique `X-Transaction-ID` header for traceability in your logs.
- All API method entries, parameters, and responses are logged with this transaction ID.
- Errors, exceptions, and successful exits are logged in detail, matching your project’s logging style.

**Suggestions for robustness:**
- Use different transaction IDs for each test to trace requests in logs.
- Validate error responses for edge cases (missing required fields, duplicates, invalid data).
- For production, mask sensitive data in logs and use HTTPS for API requests.

**You can adapt these commands to match your exact model fields and endpoint names.**