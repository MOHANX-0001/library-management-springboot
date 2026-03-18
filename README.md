# 📚 Library Management System — Spring Boot Backend

## Tech Stack
| Layer        | Technology                              |
|--------------|-----------------------------------------|
| Framework    | Spring Boot 3.2                         |
| Security     | Spring Security + JWT (jjwt 0.12)       |
| Database     | H2 (dev) / MySQL (prod)                 |
| ORM          | Spring Data JPA + Hibernate             |
| Validation   | Jakarta Bean Validation                 |
| Utilities    | Lombok                                  |

---

## Project Structure

```
src/main/java/com/library/
├── LibraryApplication.java        ← Entry point
├── config/
│   ├── SecurityConfig.java        ← Spring Security + role rules
│   ├── JwtUtil.java               ← Token generate/validate
│   ├── JwtAuthFilter.java         ← JWT filter (per request)
│   └── DataSeeder.java            ← Seeds users & books on startup
├── controller/
│   ├── AuthController.java        ← /api/auth/**
│   ├── BookController.java        ← /api/books/**
│   ├── TransactionController.java ← /api/transactions/**
│   └── AdminController.java       ← /api/admin/**
├── service/
│   ├── AuthService.java
│   ├── BookService.java
│   ├── TransactionService.java
│   └── UserDetailsServiceImpl.java
├── model/
│   ├── Book.java
│   ├── User.java
│   ├── Transaction.java
│   └── Role.java (enum: ADMIN, STUDENT)
├── repository/
│   ├── BookRepository.java
│   ├── UserRepository.java
│   └── TransactionRepository.java
├── dto/
│   ├── LoginRequest / LoginResponse
│   ├── RegisterRequest
│   ├── BookRequest / BookResponse
│   ├── ReturnResponse
│   └── ApiResponse<T>             ← Unified response wrapper
└── exception/
    ├── GlobalExceptionHandler.java
    ├── BookNotFoundException.java
    ├── BookAlreadyIssuedException.java
    ├── IssueLimitExceededException.java
    └── UserAlreadyExistsException.java
```

---

## Default Credentials (seeded on startup)

| Username | Password  | Role    |
|----------|-----------|---------|
| admin    | admin123  | ADMIN   |
| student  | pass123   | STUDENT |

---

## Running the App

```bash
# 1. Build
mvn clean install

# 2. Run
mvn spring-boot:run

# Server starts at http://localhost:8080
# H2 Console at  http://localhost:8080/h2-console
```

### Switch to MySQL
In `application.properties`, comment out H2 section and uncomment MySQL block:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/librarydb?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

---

## API Reference

All protected endpoints require the header:
```
Authorization: Bearer <token>
```

### 🔐 Auth APIs  (`/api/auth`)

| Method | Endpoint            | Auth | Description        |
|--------|---------------------|------|--------------------|
| POST   | /api/auth/login     | ❌   | Login, get JWT     |
| POST   | /api/auth/register  | ❌   | Register new user  |

**Login request body:**
```json
{ "username": "admin", "password": "admin123" }
```
**Login response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGci...",
    "username": "admin",
    "role": "ADMIN",
    "expiresIn": 86400000
  }
}
```

---

### 📖 Book APIs  (`/api/books`)

| Method | Endpoint                     | Role         | Description             |
|--------|------------------------------|--------------|-------------------------|
| GET    | /api/books                   | Any          | All books               |
| GET    | /api/books?available=true    | Any          | Available books only    |
| GET    | /api/books/{bookId}          | Any          | Single book details     |
| GET    | /api/books/search?q=java     | Any          | Search by title/author  |
| POST   | /api/books                   | ADMIN        | Add new book            |
| PUT    | /api/books/{bookId}          | ADMIN        | Update book             |
| DELETE | /api/books/{bookId}          | ADMIN        | Delete book             |
| POST   | /api/books/{bookId}/issue    | Any          | Issue book (max 3)      |
| POST   | /api/books/{bookId}/return   | Any          | Return book + fine calc |

**Add book (ADMIN):**
```json
{ "bookId": "07", "title": "Clean Code", "author": "Robert Martin" }
```

**Issue response:**
```json
{
  "success": true,
  "message": "Book issued successfully. Due in 14 days.",
  "data": { "bookId": "01", "title": "Java Programming", "dueDate": "2026-04-01", ... }
}
```

**Return response (late):**
```json
{
  "success": true,
  "message": "Book returned late. Fine: ₹30",
  "data": { "lateFee": true, "fineAmount": 30, "lateDays": 3, "dueDate": "2026-03-15" }
}
```

---

### 🧾 Transaction APIs  (`/api/transactions`)

| Method | Endpoint                 | Role    | Description              |
|--------|--------------------------|---------|--------------------------|
| GET    | /api/transactions        | Any     | Own (or all if ADMIN)    |
| GET    | /api/transactions/all    | ADMIN   | All transactions         |

---

### 🛠️ Admin APIs  (`/api/admin`)

| Method | Endpoint              | Role  | Description      |
|--------|-----------------------|-------|------------------|
| GET    | /api/admin/users      | ADMIN | List all users   |
| DELETE | /api/admin/users/{id} | ADMIN | Delete a user    |

---

## Business Rules (same as original project)

- ✅ A student can hold a maximum of **3 books** at a time
- ✅ Books are due **14 days** after issue
- ✅ Late return fine: **₹10 per day**
- ✅ ADMIN can add, update, delete books and view all transactions
- ✅ STUDENT can issue, return, search books and view own transactions
