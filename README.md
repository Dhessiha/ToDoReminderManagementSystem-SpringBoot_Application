# Todo Reminder Management System
**Spring Boot + SQLite + MVC + REST API + HTML Frontend**

---

## Project Structure
```
todo-reminder/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/todo/
│       │   ├── TodoReminderApplication.java       ← Main entry point
│       │   ├── model/
│       │   │   ├── User.java                      ← JPA Entity
│       │   │   └── Reminder.java                  ← JPA Entity
│       │   ├── repository/
│       │   │   ├── UserRepository.java            ← JPA Repository
│       │   │   └── ReminderRepository.java        ← JPA Repository
│       │   ├── service/
│       │   │   ├── UserService.java               ← Business Logic
│       │   │   └── ReminderService.java           ← Business Logic
│       │   └── controller/
│       │       ├── UserController.java            ← REST Controller
│       │       └── ReminderController.java        ← REST Controller
│       └── resources/
│           └── application.properties             ← SQLite config
└── frontend/
    └── index.html                                 ← Complete UI
```

---

## How to Run

### Step 1 — Run the Backend
```bash
cd backend
mvn spring-boot:run
```
Server starts at: http://localhost:8080
SQLite DB file `todo_reminder.db` is auto-created in the backend folder.

### Step 2 — Open the Frontend
Just open `frontend/index.html` in your browser.  
Or use VS Code Live Server.

---

## REST API Endpoints

### Users
| Method | URL | Description |
|--------|-----|-------------|
| POST | /api/users/register | Register new user |
| POST | /api/users/login | Login user |
| GET  | /api/users/{id} | Get user by ID |
| GET  | /api/users | Get all users |

### Reminders
| Method | URL | Description |
|--------|-----|-------------|
| POST | /api/reminders/add | Add reminder |
| GET  | /api/reminders/user/{userId} | Get all reminders |
| GET  | /api/reminders/{id} | Get reminder by ID |
| PUT  | /api/reminders/{id}/complete | Mark complete |
| PUT  | /api/reminders/{id}/snooze | Snooze reminder |
| GET  | /api/reminders/user/{userId}/missed | Get missed reminders |
| GET  | /api/reminders/user/{userId}/notifications | Get due alerts |
| GET  | /api/reminders/user/{userId}/summary | Daily summary |
| GET  | /api/reminders/user/{userId}/analytics | Analytics |
| DELETE | /api/reminders/{id} | Delete reminder |

---

## Tech Stack
- **Backend**: Java 17, Spring Boot 3.2, Spring Data JPA
- **Database**: SQLite (file-based, no installation needed)
- **Build**: Maven
- **Frontend**: Pure HTML + CSS + Vanilla JS
- **Architecture**: MVC (Model → Repository → Service → Controller)
