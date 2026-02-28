# 🚀 UniFlow Backend API (Java)

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![REST API](https://img.shields.io/badge/REST_API-007396?style=for-the-badge)
![Zero Dependencies](https://img.shields.io/badge/Zero_Dependencies-4CAF50?style=for-the-badge)

A lightweight, fully functional RESTful backend API built entirely from scratch using Java's native `com.sun.net.httpserver`. This project serves as the core backend for the **UniFlow** mobile application, handling HTTP requests, custom JSON parsing, and in-memory data management without relying on external frameworks like Spring Boot, Jackson, or Gson.

## ✨ Key Features

- **Zero External Dependencies:** Built strictly using core Java libraries.
- **Custom JSON Parsing:** Manually parses incoming JSON payloads and serializes Java objects into JSON responses.
- **CRUD Operations:** Supports creating, reading, and deleting tasks.
- **In-Memory Data Store:** Uses thread-safe data structures to manage state during runtime.

## 📡 API Endpoints

| Method   | Endpoint             | Description                               | Payload / Params                                |
| :------- | :------------------- | :---------------------------------------- | :---------------------------------------------- |
| `GET`    | `/api/ping`          | Health check to verify server status.     | _None_                                          |
| `GET`    | `/api/tasks`         | Retrieves a list of all current tasks.    | _None_                                          |
| `POST`   | `/api/tasks`         | Creates a new task.                       | JSON: `{"course": "...", "taskDetails": "..."}` |
| `DELETE` | `/api/tasks?id={id}` | Deletes a specific task by its unique ID. | Query Param: `id`                               |

## 💻 How to Run

1. Clone the repository and compile the Java file:
   ```bash
   git clone [https://github.com/0zan0cak/UniFlow-Backend.git](https://github.com/0zan0cak/UniFlow-Backend.git)
   javac UniFlowBackend.java
   ```
