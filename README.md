# GitHub → GitHubFirestoreSyncApplication

This project is a **Spring Boot application** that synchronizes issues from a GitHub repository into **Google Firestore**.  
It is designed for scalability, reliability, and integration with downstream systems (e.g., JIRA).

---

## 🚀 Features
- 🔑 **Authentication** to Firestore using a Google Service Account.
- 📡 **Fetch issues** from GitHub via REST API.
- 🔄 **Transform and store** issue fields (`title`, `created_at`, `state`, `html_url`).
- ⚡ **Retry with exponential backoff** on transient errors (502, 503, 504, network issues).
- ✅ **Avoid duplicates** by using the GitHub issue ID as the Firestore document ID.
- 📂 **Configurable sync** with support for `topN` recent issues.
- 👤 Metadata support: `syncedByUser`, `jiraProjectKey`.

---

## 🗂️ Project Structure
```
src/main/java/com/example/sync
├── client
│   └── GitHubClient.java       # Handles GitHub REST API calls
├── config
│   ├── AppConfig.java          # Spring Boot application config
│   └── FirestoreConfig.java    # Firestore connection setup
├── controller
│   └── SyncController.java     # REST endpoints for triggering sync
├── dto
│   └── IssueDto.java           # Data transfer object for issues
├── service
│   ├── FirestoreService.java   # Firestore persistence layer
│   └── SyncService.java        # Orchestration between GitHub and Firestore
├── util
│   └── RetryUtil.java          # Retry with exponential backoff
└── GitHubFirestoreSyncApplication.java  # Main Spring Boot entrypoint
```

---

## ⚙️ Configuration

### 1. Firestore
- Place your **Google Cloud service account JSON** somewhere safe on your machine (e.g., `src/main/resources/` locally). **Do not commit it to GitHub.**
- In `application.properties`, reference it using an environment variable:

```properties
gcp.credentials.file=${GOOGLE_APPLICATION_CREDENTIALS:}
firestore.projectId=plenary-ridge-471306-d5
gcp.project.id=plenary-ridge-471306-d5
firestore.collection=github_issues
sync.topN=5
```

- Set the environment variable:

```sh
export GOOGLE_APPLICATION_CREDENTIALS=/path/to/plenary-ridge-471306-d5-8bfc7e7e3548.json
```

---

### 2. GitHub
- Use an environment variable for your GitHub Personal Access Token (PAT):

```properties
github.token=${GITHUB_TOKEN:}
```

- Set it locally:

```sh
export GITHUB_TOKEN=ghp_xxxxxxx
```

---

## ▶️ Running the Application

1. Ensure environment variables are set (`GITHUB_TOKEN` and `GOOGLE_APPLICATION_CREDENTIALS`).
2. Run the Spring Boot application:

```sh
mvn spring-boot:run
```

- The application starts at **http://localhost:8080**.

---

## 🌐 REST API

### Trigger a Sync
```sh
curl -X POST "http://localhost:8080/api/sync?owner=octocat&repo=Hello-World&topN=5&user=user@example.com&jiraProject=PROJECT_XYZ"
```

Parameters:
- `owner` – GitHub repository owner
- `repo` – GitHub repository name
- `topN` – Number of most recent issues (default = 10)
- `user` – (optional) User who initiated sync
- `jiraProject` – (optional) Associated JIRA project key

---

## 🧪 Testing
Run all tests:

```sh
mvn clean test
```

---

## ⚠️ Notes
- **Do not commit secrets** (JSON credentials or GitHub tokens) to GitHub.
- Always use environment variables to manage sensitive information.
- `.gitignore` already excludes JSON and `application.properties` with secrets.

