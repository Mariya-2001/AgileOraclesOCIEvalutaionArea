# Intelligent Leave Request Application

## Overview

This project is a Spring Boot application developed as part of an OCI evaluation assignment. It provides an intelligent leave request workflow that combines:

- Google OAuth 2.0 authentication
- Text file upload and validation
- Oracle Database persistence
- OCI Object Storage integration
- Leave request listing and download
- Background AI-based leave categorization using OpenRouter with DeepSeek V4 Flash
- Deployment to an OCI Compute instance
- systemd service management for running the JAR in the background

The application is developed using Java 17, Spring Boot, Maven, Oracle Database, OCI Object Storage, Google OAuth 2.0, OpenRouter, and DeepSeek V4 Flash.

---

## Project Status

Completed:

- Phase 0–4 application features
- Maven project setup
- Google OAuth authentication
- Oracle Database connection
- OCI Object Storage upload
- File listing and download
- Database metadata persistence
- Application-specific object naming
- Background LLM categorization implementation
- OpenRouter API integration
- DeepSeek V4 Flash model configuration
- OpenRouter API key issue resolved
- Secure configuration using environment variables
- Local Maven build and test configuration

Remaining deployment steps:

- Transfer the final executable JAR to the OCI Compute instance
- Configure environment variables on the OCI instance
- Create and enable the systemd service
- Perform the final end-to-end deployment verification

---

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1.0 |
| Build Tool | Maven |
| Authentication | Google OAuth 2.0 |
| Database | Oracle Database Free |
| ORM | Spring Data JPA / Hibernate |
| Cloud Storage | OCI Object Storage |
| Cloud Platform | Oracle Cloud Infrastructure |
| LLM Gateway | OpenRouter |
| AI Model | DeepSeek V4 Flash |
| Local Test Database | H2 |
| Deployment | OCI Compute |
| Background Service | systemd |
| IDE | IntelliJ IDEA |
| Database Client | DbVisualizer |
| API Testing | Postman |

---

## Application Architecture

```text
User
 |
 | Google OAuth Login
 v
Spring Boot Application
 |
 +--------------------------+
 |                          |
 |                          |
 v                          v
Oracle Database         OCI Object Storage
 |                          |
 | Metadata                 | Uploaded .txt files
 |                          |
 +------------+-------------+
              |
              v
     Background LLM Job
              |
              v
         OpenRouter
              |
              v
      DeepSeek V4 Flash
              |
              v
   Update LEAVE_CATEGORY
```

---

## Main Application Flow

### 1. User Authentication

The application uses Google OAuth 2.0. The user signs in with Google before accessing the leave request application.

Local application URL:

```text
http://localhost:8092
```

Local OAuth redirect URI:

```text
http://localhost:8092/login/oauth2/code/google
```

For production deployment, Google OAuth should use a domain with HTTPS instead of a raw public IP over HTTP.

---

### 2. Leave Request Upload

The user uploads a `.txt` leave request file. The application:

1. Validates the uploaded file.
2. Extracts its text content.
3. Uploads the original file to OCI Object Storage.
4. Saves metadata in Oracle Database.
5. Stores the extracted text in `REASON_FOR_LEAVE`.
6. Saves `LEAVE_CATEGORY` as `NULL` until the background AI job categorizes it.

Example:

```text
Uploaded file:
sick-leave.txt

Stored OCI object:
App1-Mariya-sick-leave.txt
```

---

## OCI Object Naming Convention

This deployment uses the prefix:

```text
App1-Mariya
```

Objects are stored using:

```text
App1-Mariya-<original-filename>
```

Examples:

```text
App1-Mariya-sick-leave.txt
App1-Mariya-annual-leave.txt
App1-Mariya-emergency.txt
```

Application property:

```properties
oci.object-prefix=${OCI_OBJECT_PREFIX:App1-Mariya}
```

This allows the application to distinguish its files from files uploaded by another application using the same OCI Object Storage bucket.

---

## Oracle Database

The application connects to Oracle Database Free.

Recommended configuration:

```properties
spring.datasource.url=${DB_URL:jdbc:oracle:thin:@//localhost:1526/FREEPDB1}
spring.datasource.driver-class-name=oracle.jdbc.OracleDriver
spring.datasource.username=${DB_USERNAME:app1}
spring.datasource.password=${DB_PASSWORD}
```

When running locally, an SSH tunnel is used to forward:

```text
Windows localhost:1526
        |
        v
PuTTY SSH Tunnel
        |
        v
OCI Compute localhost:1526
        |
        v
Docker port 1526 -> Oracle port 1521
```

Verify the local tunnel using:

```powershell
Test-NetConnection localhost -Port 1526
```

Expected:

```text
TcpTestSucceeded : True
```

---

## Database Table

Main table:

```text
LEAVE_REQUESTS
```

Important fields include:

```text
ID
AUTHENTICATED_USER
ORIGINAL_FILE_NAME
CONTENT_TYPE
FILE_SIZE
LEAVE_CATEGORY
MATCHED_KEYWORDS
UPLOAD_TIMESTAMP
FILE_DATA
OCI_OBJECT_NAME
OCI_OBJECT_ID
REASON_FOR_LEAVE
```

The `REASON_FOR_LEAVE` column was added for Phase 5:

```sql
ALTER TABLE LEAVE_REQUESTS
ADD REASON_FOR_LEAVE VARCHAR2(4000);
```

The `LEAVE_CATEGORY` column allows `NULL` values:

```sql
ALTER TABLE LEAVE_REQUESTS
MODIFY LEAVE_CATEGORY NULL;
```

This is required because new leave requests are initially uncategorized and are categorized later by the background LLM job.

---

## Phase 4 — List and Download Files

### List Files

Endpoint:

```http
GET /api/leave-requests/files
```

Purpose:

- Lists OCI Object Storage objects belonging to this application.
- Filters objects using the application marker/prefix.
- Enriches the result using Oracle Database metadata.

### Download File

Endpoint:

```http
GET /api/leave-requests/files/download?objectName=<object-name>
```

Example:

```http
GET /api/leave-requests/files/download?objectName=App1-Mariya-sick-leave.txt
```

The application verifies the file belongs to the current deployment, reads its metadata from Oracle Database, fetches it from OCI Object Storage, and returns it as a downloadable attachment with the correct filename and content type.

---

## Postman Authentication

The API endpoints require authentication because Spring Security protects application requests.

For local testing:

1. Sign in through the browser using Google OAuth.
2. Open browser Developer Tools.
3. Go to `Application -> Cookies -> http://localhost:8092`.
4. Copy the `JSESSIONID` value.
5. In Postman, add a cookie for domain `localhost` with name `JSESSIONID`.
6. Send the API request.

Do not share the session cookie.

---

## Phase 5 — Background AI Categorization

Phase 5 introduces a background process that categorizes leave requests using OpenRouter with the DeepSeek V4 Flash model.

The job searches for records where:

```sql
LEAVE_CATEGORY IS NULL
AND REASON_FOR_LEAVE IS NOT NULL
```

The workflow is:

```text
Oracle Database
      |
      | find uncategorized requests
      v
LeaveCategorizationJob
      |
      | reason_for_leave
      v
DeepSeekCategorizationService
      |
      | OpenAI-compatible request
      v
OpenRouter API
      |
      v
DeepSeek V4 Flash
      |
      | category
      v
Java validation
      |
      v
UPDATE LEAVE_CATEGORY
```

---

## LLM Package

AI-specific code is placed under:

```text
src/main/java/com/agileoracles/leave_portal_app/llm
```

Files:

```text
llm/
├── DeepSeekProperties.java
├── DeepSeekCategorizationService.java
└── LeaveCategorizationJob.java
```

### DeepSeekProperties

Stores LLM configuration such as:

- API key
- OpenRouter base URL
- model identifier
- scheduled job delay

### DeepSeekCategorizationService

Responsibilities:

- Build the leave classification prompt.
- Send an OpenAI-compatible request to OpenRouter.
- Use the DeepSeek V4 Flash model.
- Receive the model response.
- Extract the returned leave category.
- Validate the result before saving it.

### LeaveCategorizationJob

Responsibilities:

- Run automatically in the background.
- Find uncategorized database rows.
- Read `REASON_FOR_LEAVE`.
- Call the LLM categorization service.
- Update `LEAVE_CATEGORY`.
- Continue processing other rows if one row fails.

---

## Allowed Leave Categories

The LLM response is validated against an allowed list, for example:

```text
Sick Leave
Annual Leave
Emergency Leave
Maternity Leave
Unpaid Leave
Other
```

The application does not blindly save arbitrary AI-generated text into the database. If the returned result does not match an allowed value, the update is rejected and the row remains uncategorized.

---

## Background Scheduling

Scheduling is enabled in `LeavePortalAppApplication.java` using:

```java
@EnableScheduling
```

The background job delay is configured using:

```properties
llm.job-delay=${LLM_JOB_DELAY:60000}
```

Default:

```text
60000 ms = 60 seconds
```

Example log:

```text
AI leave categorization job started
Pending leave requests found: 2
Processing leave request ID: 21
Leave request 21 categorized as: Sick Leave
AI leave categorization job finished
```

---

## OpenRouter / DeepSeek Configuration

The application uses OpenRouter as the OpenAI-compatible API gateway and DeepSeek V4 Flash as the model.

```properties
llm.api-key=${LLM_API_KEY}
llm.base-url=${LLM_BASE_URL:https://openrouter.ai/api/v1}
llm.model=${LLM_MODEL:deepseek/deepseek-v4-flash}
llm.job-delay=${LLM_JOB_DELAY:60000}
```

The OpenRouter API key issue has been resolved. The application now uses the correct OpenRouter-compatible configuration rather than sending the key directly to the DeepSeek API.

The request endpoint is:

```text
https://openrouter.ai/api/v1/chat/completions
```

Authentication uses:

```text
Authorization: Bearer <OPENROUTER_API_KEY>
```

OpenRouter acts as the gateway, while DeepSeek V4 Flash performs the leave classification.

---

## Secure `application.properties`

The committed `application.properties` should not contain secret values.

Recommended configuration:

```properties
# Application
spring.application.name=leave_portal_app
server.port=${SERVER_PORT:8092}

# File Upload
spring.servlet.multipart.max-file-size=${MAX_FILE_SIZE:10MB}
spring.servlet.multipart.max-request-size=${MAX_REQUEST_SIZE:10MB}

# Google OAuth
spring.security.oauth2.client.registration.google.client-id=${GOOGLE_CLIENT_ID}
spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}
spring.security.oauth2.client.registration.google.scope=openid,profile,email

# Oracle Database
spring.datasource.url=${DB_URL:jdbc:oracle:thin:@//localhost:1526/FREEPDB1}
spring.datasource.driver-class-name=oracle.jdbc.OracleDriver
spring.datasource.username=${DB_USERNAME:app1}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=${DDL_AUTO:update}

# OCI Object Storage
oci.bucket-name=${OCI_BUCKET_NAME:leave-bucket-pair-03}
oci.config-file=${OCI_CONFIG_FILE}
oci.profile=${OCI_PROFILE:DEFAULT}
oci.object-prefix=${OCI_OBJECT_PREFIX:App1-Mariya}

# OpenRouter / DeepSeek
llm.api-key=${LLM_API_KEY}
llm.base-url=${LLM_BASE_URL:https://openrouter.ai/api/v1}
llm.model=${LLM_MODEL:deepseek/deepseek-v4-flash}
llm.job-delay=${LLM_JOB_DELAY:60000}
```

Secrets are supplied through environment variables instead of being committed to GitHub.

---

## Required Environment Variables

### Local Windows

```powershell
$env:DB_PASSWORD="<oracle-password>"
$env:GOOGLE_CLIENT_ID="<google-client-id>"
$env:GOOGLE_CLIENT_SECRET="<google-client-secret>"
$env:LLM_API_KEY="<openrouter-api-key>"
$env:OCI_CONFIG_FILE="C:/Users/<username>/Desktop/.oci/config-2"
```

Optional:

```powershell
$env:DB_USERNAME="app1"
$env:OCI_BUCKET_NAME="leave-bucket-pair-03"
$env:OCI_PROFILE="DEFAULT"
$env:OCI_OBJECT_PREFIX="App1-Mariya"
$env:LLM_BASE_URL="https://openrouter.ai/api/v1"
$env:LLM_MODEL="deepseek/deepseek-v4-flash"
$env:LLM_JOB_DELAY="60000"
```

### OCI Linux

```bash
export DB_PASSWORD="<oracle-password>"
export GOOGLE_CLIENT_ID="<google-client-id>"
export GOOGLE_CLIENT_SECRET="<google-client-secret>"
export LLM_API_KEY="<openrouter-api-key>"
export OCI_CONFIG_FILE="/home/opc/Mariya/.oci/config-2"
export OCI_PROFILE="DEFAULT"
export OCI_OBJECT_PREFIX="App1-Mariya"
```

For production, runtime variables should be configured through the systemd service or a protected environment file.

---

## Local Build and Test

Run tests:

```powershell
.\mvnw.cmd clean test
```

Tests use an H2 in-memory database, H2 dialect, mocked OCI Object Storage client, fake OAuth values, and fake LLM values so they do not depend on real external services.

Build the executable JAR:

```powershell
.\mvnw.cmd clean package
```

Generated JAR:

```text
target/leave_portal_app-0.0.1-SNAPSHOT.jar
```

Run locally:

```powershell
.\mvnw.cmd spring-boot:run
```

or:

```powershell
java -jar target/leave_portal_app-0.0.1-SNAPSHOT.jar
```

---

## OCI Deployment Notes

On the OCI Compute instance, Oracle is exposed through Docker on host port `1526`.

Check:

```bash
sudo docker ps
sudo ss -ltnp | grep 1526
```

The application JAR can be placed under:

```text
/home/opc/Mariya/leave-app
```

Before running the JAR, ensure the OCI config path points to the Linux file rather than a Windows path:

```bash
export OCI_CONFIG_FILE="/home/opc/Mariya/.oci/config-2"
```

Then run:

```bash
cd /home/opc/Mariya/leave-app
java -jar leave_portal_app-0.0.1-SNAPSHOT.jar
```

A previous deployment issue occurred because the JAR was still trying to use a Windows path such as:

```text
C:/Users/.../.oci/config-2
```

Using `${OCI_CONFIG_FILE}` allows the same JAR to run correctly on Windows and Linux.

---

## systemd Service

After confirming the JAR runs manually, create:

```text
/etc/systemd/system/leave-portal-mariya.service
```

Store runtime values in a protected file such as:

```text
/home/opc/Mariya/leave-app/leave-portal.env
```

Example:

```text
DB_PASSWORD=<oracle-password>
GOOGLE_CLIENT_ID=<google-client-id>
GOOGLE_CLIENT_SECRET=<google-client-secret>
LLM_API_KEY=<openrouter-api-key>
OCI_CONFIG_FILE=/home/opc/Mariya/.oci/config-2
OCI_PROFILE=DEFAULT
OCI_OBJECT_PREFIX=App1-Mariya
```

Protect it:

```bash
chmod 600 /home/opc/Mariya/leave-app/leave-portal.env
```

Example service:

```ini
[Unit]
Description=Leave Portal Application - Mariya
After=network.target docker.service
Wants=docker.service

[Service]
User=opc
WorkingDirectory=/home/opc/Mariya/leave-app
EnvironmentFile=/home/opc/Mariya/leave-app/leave-portal.env
ExecStart=/usr/bin/java -jar /home/opc/Mariya/leave-app/leave_portal_app-0.0.1-SNAPSHOT.jar
Restart=always
RestartSec=5

[Install]
WantedBy=multi-user.target
```

Enable and start:

```bash
sudo systemctl daemon-reload
sudo systemctl enable leave-portal-mariya
sudo systemctl start leave-portal-mariya
```

Check status:

```bash
sudo systemctl status leave-portal-mariya
```

View logs:

```bash
sudo journalctl -u leave-portal-mariya -f
```

---

## Why systemd Is Used

The systemd service allows the Spring Boot JAR to run continuously in the background on the OCI Compute instance. It can start automatically after reboot, restart if it unexpectedly stops, and provides centralized logs through `journalctl`.

---

## Security Notes

Never commit:

```text
Database passwords
Google OAuth client secrets
OpenRouter API keys
OCI private keys
OCI PEM files
Session cookies
```

Recommended `.gitignore` entries:

```gitignore
target/
.idea/
*.iml
.env
*.env
.oci/
*.pem
*.ppk
application-local.properties
application-secret.properties
*.log
```

If a real secret was previously committed, rotate or replace it before using the repository publicly.

---

## Troubleshooting

### ORA-12541

If Oracle is not reachable locally:

```powershell
Test-NetConnection localhost -Port 1526
```

If false, reconnect PuTTY with local forwarding:

```text
Source port: 1526
Destination: localhost:1526
Type: Local
```

### OCI Config File Not Found

Use environment-specific paths through:

```properties
oci.config-file=${OCI_CONFIG_FILE}
```

Windows example:

```text
C:/Users/<username>/Desktop/.oci/config-2
```

OCI Linux example:

```text
/home/opc/Mariya/.oci/config-2
```

Also ensure the `key_file=` entry inside the OCI config points to an existing PEM file on the same machine.

### OpenRouter / LLM

The application uses OpenRouter, not the direct DeepSeek API.

Correct base URL:

```text
https://openrouter.ai/api/v1
```

Correct model:

```text
deepseek/deepseek-v4-flash
```

The API key is supplied through:

```text
LLM_API_KEY
```

---

## Phase 5 Bonus — Bulk Categorization

The optional bonus can categorize at least 10 records using one LLM request rather than one request per record.

Conceptual flow:

```text
10+ Oracle records
      |
      v
One JSON prompt
      |
      v
One OpenRouter API call
      |
      v
DeepSeek V4 Flash
      |
      v
JSON results with IDs + categories
      |
      v
Validate results
      |
      v
Bulk update Oracle
```

---

## Final Demonstration Checklist

- Google OAuth login works.
- `.txt` file upload works.
- OCI Object Storage receives the file.
- Object name uses `App1-Mariya-<filename>`.
- Oracle stores file metadata.
- `REASON_FOR_LEAVE` contains extracted leave text.
- `LEAVE_CATEGORY` starts as `NULL` for Phase 5.
- List API returns this application's files.
- Download API downloads the correct file.
- Background AI job finds uncategorized records.
- OpenRouter successfully routes requests to DeepSeek V4 Flash.
- Valid LLM output updates `LEAVE_CATEGORY`.
- JAR runs successfully on OCI.
- systemd keeps the application running.
- `systemctl status` reports the service as active.
- `journalctl` displays the Spring Boot logs.

---

## Author

**Mariya**

Project: Intelligent Leave Request Application using OCI
