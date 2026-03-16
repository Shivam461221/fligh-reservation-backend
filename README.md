# ✈️ Flight Reservation Backend

A RESTful backend application built with **Spring Boot 3**, **MySQL**, and **JWT Authentication** for managing flight reservations. The system supports user registration, login, flight search, booking management, ticket PDF generation, and email-based password reset.

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Core language |
| Spring Boot 3.3.5 | Application framework |
| Spring Security + JWT | Authentication & Authorization |
| Spring Data JPA / Hibernate | ORM & Database interaction |
| MySQL | Relational database |
| Spring Mail (Gmail SMTP) | Email notifications & password reset |
| iTextPDF | Ticket PDF generation |
| Maven | Build tool |

---

## 📁 Project Structure

```
src/
├── main/java/com/shivam/flightreservationapp/
│   ├── components/         # JWT filter, Admin initializer
│   ├── configuration/      # Security config, CORS, Exception handler
│   ├── controllers/        # REST API controllers
│   ├── dtos/               # Request/Response data transfer objects
│   ├── entities/           # JPA entities (User, Flight, Booking, Route)
│   ├── repositories/       # Spring Data JPA repositories
│   └── services/           # Business logic
└── resources/
    └── application.properties
```

---

## ⚙️ Configuration

Create an `application.properties` or use environment variables:

```properties
spring.datasource.url=${DATASOURCE_URL}
spring.datasource.username=${DATASOURCE_USER}
spring.datasource.password=${DATASOURCE_PASSWORD}
frontend.url=${FRONTEND_URL}

spring.mail.username=${MAIL_USERNAME}
spring.mail.password=${MAIL_PASSWORD}
```

### Example Environment Variables

| Variable | Example Value |
|---|---|
| `DATASOURCE_URL` | `jdbc:mysql://localhost:3306/flight_db` |
| `DATASOURCE_USER` | `root` |
| `DATASOURCE_PASSWORD` | `yourpassword` |
| `FRONTEND_URL` | `http://localhost:3000` |
| `MAIL_USERNAME` | `youremail@gmail.com` |
| `MAIL_PASSWORD` | `your_gmail_app_password` |

---

## 🚀 Running the Application

```bash
# Clone the repository
git clone https://github.com/Shivam461221/fligh-reservation-backend.git
cd fligh-reservation-backend

# Set environment variables and run
./mvnw spring-boot:run
```

The server starts at: `http://localhost:8080`

### Default Admin Account

On first startup, a default admin is auto-created:

| Field | Value |
|---|---|
| Username | `admin` |
| Password | `admin123` |

---

## 🔐 Authentication

This API uses **JWT (JSON Web Token)** based authentication.

After login, copy the `token` from the response and use it in every protected request:

```
Key:    Authorization
Value:  Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huX2RvZSJ9...
```

### Roles

| Role | Access |
|---|---|
| `ROLE_ADMIN` | Full access — manage flights, routes, users |
| `ROLE_USER` | Book flights, view bookings, download tickets |

---

## 📌 API Reference with Postman-Ready Dummy Data

> **Base URL:** `http://localhost:8080`  
> **Content-Type Header** (for all POST/PUT requests): `Content-Type: application/json`

---

### 👤 User APIs

---

#### 1. Register a New User

| Field | Value |
|---|---|
| **Method** | `POST` |
| **URL** | `http://localhost:8080/api/users/register?isAdmin=false` |
| **Auth** | None |
| **Body Type** | `raw → JSON` |

**Request Body (copy & paste into Postman):**
```json
{
  "username": "john_doe",
  "password": "pass1234",
  "email": "john@example.com",
  "gender": "Male",
  "contactNumber": "9876543210",
  "age": 28
}
```

**✅ Success Response `200 OK`:**
```
User registered successfully
```

**❌ Error Response `500`:**
```
Error: Username already exists
```

> 💡 **Tip:** To register an **admin user**, change query param to `?isAdmin=true` and call this endpoint while authenticated as an existing admin.

---

#### 2. Login

| Field | Value |
|---|---|
| **Method** | `POST` |
| **URL** | `http://localhost:8080/api/users/login` |
| **Auth** | None |
| **Body Type** | `raw → JSON` |

**Request Body — Regular User:**
```json
{
  "username": "john_doe",
  "password": "pass1234"
}
```

**Request Body — Default Admin:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**✅ Success Response `200 OK`:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huX2RvZSIsImlhdCI6MTcxNTAwMDAwMCwiZXhwIjoxNzE1MDg2NDAwfQ.abc123xyz",
  "username": "john_doe",
  "roles": ["ROLE_USER"]
}
```

> 🔑 **Important:** Copy the `token` value. For all protected APIs below, add this header:
> ```
> Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
> ```

**❌ Error Response `401`:**
```
Invalid username or password
```

---

#### 3. Get User by ID

| Field | Value |
|---|---|
| **Method** | `GET` |
| **URL** | `http://localhost:8080/api/users/1` |
| **Auth** | Bearer Token |
| **Body** | None |

**Headers:**
```
Authorization: Bearer <paste_your_token_here>
```

**✅ Success Response `200 OK`:**
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "gender": "Male",
  "contactNumber": "9876543210",
  "age": 28,
  "roles": ["ROLE_USER"]
}
```

**❌ Error Response `404`:**
```
User not found
```

---

#### 4. Get All Users

| Field | Value |
|---|---|
| **Method** | `GET` |
| **URL** | `http://localhost:8080/api/users/userList` |
| **Auth** | Bearer Token |
| **Body** | None |

**Headers:**
```
Authorization: Bearer <paste_your_token_here>
```

**✅ Success Response `200 OK`:**
```json
[
  {
    "id": 1,
    "username": "admin",
    "email": null,
    "gender": null,
    "contactNumber": null,
    "age": 0,
    "roles": ["ROLE_ADMIN", "ROLE_USER"]
  },
  {
    "id": 2,
    "username": "john_doe",
    "email": "john@example.com",
    "gender": "Male",
    "contactNumber": "9876543210",
    "age": 28,
    "roles": ["ROLE_USER"]
  }
]
```

---

#### 5. Update User

| Field | Value |
|---|---|
| **Method** | `PUT` |
| **URL** | `http://localhost:8080/api/users/update/2` |
| **Auth** | Bearer Token |
| **Body Type** | `raw → JSON` |

**Headers:**
```
Authorization: Bearer <paste_your_token_here>
Content-Type: application/json
```

**Request Body (copy & paste into Postman):**
```json
{
  "username": "john_doe",
  "email": "john_updated@example.com",
  "gender": "Male",
  "contactNumber": "9000011112",
  "age": 29
}
```

**✅ Success Response `200 OK`:**
```
User updated successfully
```

**❌ Error Response `404`:**
```
User not found
```

---

#### 6. Change Password

| Field | Value |
|---|---|
| **Method** | `POST` |
| **URL** | `http://localhost:8080/api/users/change-password` |
| **Auth** | Bearer Token |
| **Body Type** | `raw → JSON` |

**Headers:**
```
Authorization: Bearer <paste_your_token_here>
Content-Type: application/json
```

**Request Body (copy & paste into Postman):**
```json
{
  "userId": 2,
  "oldPassword": "pass1234",
  "newPassword": "newSecurePass@99"
}
```

**✅ Success Response `200 OK`:**
```
Password changed successfully
```

**❌ Error Response `400`:**
```
Old password incorrect or new password invalid
```

---

### 🔑 Auth APIs

---

#### 7. Forgot Password

| Field | Value |
|---|---|
| **Method** | `POST` |
| **URL** | `http://localhost:8080/api/auth/forgot-password?email=john@example.com` |
| **Auth** | None |
| **Body** | None |

> Replace `john@example.com` with the email address used during registration.

**✅ Success Response `200 OK`:**
```
Password reset email sent.
```

---

#### 8. Reset Password

| Field | Value |
|---|---|
| **Method** | `POST` |
| **URL** | `http://localhost:8080/api/auth/reset-password?token=abc123resettoken&newPassword=MyNewPass@2025` |
| **Auth** | None |
| **Body** | None |

> The `token` value is sent to the user's email by the Forgot Password API. Copy it from the link in the email and paste it here.

**✅ Success Response `200 OK`:**
```
Password reset successfully.
```

---

### ✈️ Flight APIs

> 🔒 Create, Update, Delete, and Auto-Generate endpoints require **ADMIN** role.  
> Login as `admin` / `admin123` and use that token for these endpoints.

---

#### 9. Create a Flight

| Field | Value |
|---|---|
| **Method** | `POST` |
| **URL** | `http://localhost:8080/api/flights/create` |
| **Auth** | Bearer Token (Admin) |
| **Body Type** | `raw → JSON` |

**Headers:**
```
Authorization: Bearer <admin_token_here>
Content-Type: application/json
```

**Request Body (copy & paste into Postman):**
```json
{
  "flightNumber": "AI-101",
  "origin": "Delhi",
  "destination": "Mumbai",
  "departureDate": "2025-06-15",
  "departureTime": "08:30:00"
}
```

**More dummy flights you can create:**
```json
{
  "flightNumber": "6E-202",
  "origin": "Mumbai",
  "destination": "Bangalore",
  "departureDate": "2025-06-15",
  "departureTime": "11:00:00"
}
```
```json
{
  "flightNumber": "SG-303",
  "origin": "Bangalore",
  "destination": "Chennai",
  "departureDate": "2025-06-16",
  "departureTime": "14:45:00"
}
```
```json
{
  "flightNumber": "UK-404",
  "origin": "Kolkata",
  "destination": "Hyderabad",
  "departureDate": "2025-06-17",
  "departureTime": "07:15:00"
}
```

**✅ Success Response `201 Created`:**
```json
{
  "id": 1,
  "flightNumber": "AI-101",
  "origin": "Delhi",
  "destination": "Mumbai",
  "departureDate": "2025-06-15",
  "departureTime": "08:30:00"
}
```

---

#### 10. Get All Flights

| Field | Value |
|---|---|
| **Method** | `GET` |
| **URL** | `http://localhost:8080/api/flights/all` |
| **Auth** | Bearer Token |
| **Body** | None |

**Headers:**
```
Authorization: Bearer <paste_your_token_here>
```

**✅ Success Response `200 OK`:**
```json
[
  {
    "id": 1,
    "flightNumber": "AI-101",
    "origin": "Delhi",
    "destination": "Mumbai",
    "departureDate": "2025-06-15",
    "departureTime": "08:30:00"
  },
  {
    "id": 2,
    "flightNumber": "6E-202",
    "origin": "Mumbai",
    "destination": "Bangalore",
    "departureDate": "2025-06-15",
    "departureTime": "11:00:00"
  }
]
```

---

#### 11. Search Flights

| Field | Value |
|---|---|
| **Method** | `GET` |
| **URL** | `http://localhost:8080/api/flights/search?origin=Delhi&destination=Mumbai&departureDate=2025-06-15` |
| **Auth** | Bearer Token |
| **Body** | None |

**Headers:**
```
Authorization: Bearer <paste_your_token_here>
```

**Query Parameters:**

| Param | Value |
|---|---|
| `origin` | `Delhi` |
| `destination` | `Mumbai` |
| `departureDate` | `2025-06-15` |

**✅ Success Response `200 OK`:**
```json
[
  {
    "id": 1,
    "flightNumber": "AI-101",
    "origin": "Delhi",
    "destination": "Mumbai",
    "departureDate": "2025-06-15",
    "departureTime": "08:30:00"
  }
]
```

**No flights found `200 OK`:**
```json
[]
```

---

#### 12. Update a Flight

| Field | Value |
|---|---|
| **Method** | `PUT` |
| **URL** | `http://localhost:8080/api/flights/update/1` |
| **Auth** | Bearer Token (Admin) |
| **Body Type** | `raw → JSON` |

**Headers:**
```
Authorization: Bearer <admin_token_here>
Content-Type: application/json
```

**Request Body (copy & paste into Postman):**
```json
{
  "flightNumber": "AI-101",
  "origin": "Delhi",
  "destination": "Bangalore",
  "departureDate": "2025-06-20",
  "departureTime": "09:00:00"
}
```

**✅ Success Response `200 OK`:**
```json
{
  "id": 1,
  "flightNumber": "AI-101",
  "origin": "Delhi",
  "destination": "Bangalore",
  "departureDate": "2025-06-20",
  "departureTime": "09:00:00"
}
```

---

#### 13. Delete a Flight

| Field | Value |
|---|---|
| **Method** | `DELETE` |
| **URL** | `http://localhost:8080/api/flights/delete/1` |
| **Auth** | Bearer Token (Admin) |
| **Body** | None |

**Headers:**
```
Authorization: Bearer <admin_token_here>
```

**✅ Success Response `200 OK`:**
```
Flight deleted successfully
```

---

#### 14. Auto-Generate Test Flights

| Field | Value |
|---|---|
| **Method** | `GET` |
| **URL** | `http://localhost:8080/api/flights/generate-test-flights` |
| **Auth** | Bearer Token (Admin) |
| **Body** | None |

> ⚠️ **Important:** Create at least one Route first (see API #16) before calling this. It generates flights for the **next 7 days** based on existing routes.

**Headers:**
```
Authorization: Bearer <admin_token_here>
```

**✅ Success Response `200 OK`:**
```
Test flights generated for next 7 days based on available routes.
```

---

### 🗺️ Route APIs

> 🔒 All route endpoints require **ADMIN** JWT Token.

---

#### 15. Get All Routes

| Field | Value |
|---|---|
| **Method** | `GET` |
| **URL** | `http://localhost:8080/api/routes` |
| **Auth** | Bearer Token (Admin) |
| **Body** | None |

**Headers:**
```
Authorization: Bearer <admin_token_here>
```

**✅ Success Response `200 OK`:**
```json
[
  {
    "id": 1,
    "origin": "Delhi",
    "destination": "Mumbai",
    "preferredTime": "08:30"
  },
  {
    "id": 2,
    "origin": "Mumbai",
    "destination": "Bangalore",
    "preferredTime": "11:00"
  }
]
```

---

#### 16. Create a Route

| Field | Value |
|---|---|
| **Method** | `POST` |
| **URL** | `http://localhost:8080/api/routes` |
| **Auth** | Bearer Token (Admin) |
| **Body Type** | `raw → JSON` |

**Headers:**
```
Authorization: Bearer <admin_token_here>
Content-Type: application/json
```

**Request Body (copy & paste into Postman):**
```json
{
  "origin": "Delhi",
  "destination": "Mumbai",
  "preferredTime": "08:30"
}
```

**More dummy routes you can create:**
```json
{
  "origin": "Mumbai",
  "destination": "Bangalore",
  "preferredTime": "11:00"
}
```
```json
{
  "origin": "Bangalore",
  "destination": "Chennai",
  "preferredTime": "14:45"
}
```
```json
{
  "origin": "Kolkata",
  "destination": "Hyderabad",
  "preferredTime": "07:15"
}
```

**✅ Success Response `200 OK`:**
```json
{
  "id": 1,
  "origin": "Delhi",
  "destination": "Mumbai",
  "preferredTime": "08:30"
}
```

---

#### 17. Delete a Route

| Field | Value |
|---|---|
| **Method** | `DELETE` |
| **URL** | `http://localhost:8080/api/routes/1` |
| **Auth** | Bearer Token (Admin) |
| **Body** | None |

**Headers:**
```
Authorization: Bearer <admin_token_here>
```

**✅ Success Response `200 OK`**

---

### 🎫 Booking APIs

> 🔒 All booking endpoints require a **User** JWT Token.

---

#### 18. Book a Flight

| Field | Value |
|---|---|
| **Method** | `POST` |
| **URL** | `http://localhost:8080/api/bookings/book?flightId=1&seatNumber=12A` |
| **Auth** | Bearer Token (User) |
| **Body** | None |

> The logged-in user from the JWT token is automatically set as the passenger.

**Headers:**
```
Authorization: Bearer <user_token_here>
```

**Query Parameters:**

| Param | Example Values |
|---|---|
| `flightId` | `1` (use an ID returned from Get All Flights) |
| `seatNumber` | `12A`, `14B`, `22C`, `5F` |

**More URLs to test different seats:**
```
POST http://localhost:8080/api/bookings/book?flightId=1&seatNumber=14B
POST http://localhost:8080/api/bookings/book?flightId=2&seatNumber=22C
POST http://localhost:8080/api/bookings/book?flightId=3&seatNumber=5F
```

**✅ Success Response `200 OK`:**
```
Booking successful! Your booking ID is: 1
```

> 📝 **Note down the booking ID** — you'll need it for the next APIs.

---

#### 19. Get Bookings by User ID

| Field | Value |
|---|---|
| **Method** | `GET` |
| **URL** | `http://localhost:8080/api/bookings/user/2` |
| **Auth** | Bearer Token |
| **Body** | None |

> Replace `2` in the URL with the actual user ID (from Login or Get User response).

**Headers:**
```
Authorization: Bearer <paste_your_token_here>
```

**✅ Success Response `200 OK`:**
```json
[
  {
    "id": 1,
    "user": {
      "id": 2,
      "username": "john_doe",
      "email": "john@example.com",
      "gender": "Male",
      "contactNumber": "9876543210",
      "age": 28,
      "roles": ["ROLE_USER"]
    },
    "flight": {
      "id": 1,
      "flightNumber": "AI-101",
      "origin": "Delhi",
      "destination": "Mumbai",
      "departureDate": "2025-06-15",
      "departureTime": "08:30:00"
    },
    "bookingDate": "2025-06-01",
    "seatNumber": "12A"
  }
]
```

---

#### 20. Get Booking Details by Booking ID

| Field | Value |
|---|---|
| **Method** | `GET` |
| **URL** | `http://localhost:8080/api/bookings/details/1` |
| **Auth** | Bearer Token |
| **Body** | None |

> Replace `1` with the booking ID received after booking a flight.

**Headers:**
```
Authorization: Bearer <paste_your_token_here>
```

**✅ Success Response `200 OK`:**
```json
{
  "id": 1,
  "user": {
    "id": 2,
    "username": "john_doe",
    "email": "john@example.com",
    "gender": "Male",
    "contactNumber": "9876543210",
    "age": 28,
    "roles": ["ROLE_USER"]
  },
  "flight": {
    "id": 1,
    "flightNumber": "AI-101",
    "origin": "Delhi",
    "destination": "Mumbai",
    "departureDate": "2025-06-15",
    "departureTime": "08:30:00"
  },
  "bookingDate": "2025-06-01",
  "seatNumber": "12A"
}
```

---

#### 21. Download Ticket as PDF

| Field | Value |
|---|---|
| **Method** | `GET` |
| **URL** | `http://localhost:8080/api/bookings/download-ticket/1` |
| **Auth** | Bearer Token |
| **Body** | None |

> Replace `1` with the actual booking ID.

**Headers:**
```
Authorization: Bearer <paste_your_token_here>
```

**✅ Success Response:**
Returns a downloadable PDF file `ticket_1.pdf` with the flight ticket.

> 💡 **In Postman:** Click **"Send and Download"** (arrow next to Send button) instead of Send, to save the PDF to your computer.

**❌ Error Response `500`:**
```
Booking not found with ID: 1
```

---

## 🧪 Step-by-Step Postman Test Flow

Follow these steps **in order** for a complete end-to-end test:

### Step 1 — Register a User
```
POST http://localhost:8080/api/users/register?isAdmin=false
Body: { "username": "john_doe", "password": "pass1234", "email": "john@example.com", "gender": "Male", "contactNumber": "9876543210", "age": 28 }
```

### Step 2 — Login as User (copy token)
```
POST http://localhost:8080/api/users/login
Body: { "username": "john_doe", "password": "pass1234" }
→ Copy the "token" value from response
```

### Step 3 — Login as Admin (copy admin token)
```
POST http://localhost:8080/api/users/login
Body: { "username": "admin", "password": "admin123" }
→ Copy the "token" value — this is your admin token
```

### Step 4 — Create a Route (Admin)
```
POST http://localhost:8080/api/routes
Header: Authorization: Bearer <admin_token>
Body: { "origin": "Delhi", "destination": "Mumbai", "preferredTime": "08:30" }
```

### Step 5 — Auto-Generate Flights (Admin)
```
GET http://localhost:8080/api/flights/generate-test-flights
Header: Authorization: Bearer <admin_token>
→ Flights for next 7 days are now created
```

### Step 6 — Search for Flights
```
GET http://localhost:8080/api/flights/search?origin=Delhi&destination=Mumbai&departureDate=2025-06-15
Header: Authorization: Bearer <user_token>
→ Note the flight "id" from the response
```

### Step 7 — Book a Flight
```
POST http://localhost:8080/api/bookings/book?flightId=1&seatNumber=12A
Header: Authorization: Bearer <user_token>
→ Note the Booking ID from the response
```

### Step 8 — View Your Bookings
```
GET http://localhost:8080/api/bookings/user/2
Header: Authorization: Bearer <user_token>
```

### Step 9 — Download PDF Ticket
```
GET http://localhost:8080/api/bookings/download-ticket/1
Header: Authorization: Bearer <user_token>
→ In Postman, use "Send and Download" to save the PDF
```

---

## 📊 Data Models

### User
| Field | Type | Description |
|---|---|---|
| id | Long | Auto-generated ID |
| username | String | Unique username |
| password | String | BCrypt hashed |
| email | String | User email |
| gender | String | Male / Female / Other |
| contactNumber | String | Phone number |
| age | int | User age |
| roles | Set\<String\> | ROLE_USER, ROLE_ADMIN |

### Flight
| Field | Type | Description |
|---|---|---|
| id | Long | Auto-generated ID |
| flightNumber | String | e.g. AI-101 |
| origin | String | Departure city |
| destination | String | Arrival city |
| departureDate | LocalDate | yyyy-MM-dd |
| departureTime | LocalTime | HH:mm:ss |

### Booking
| Field | Type | Description |
|---|---|---|
| id | Long | Auto-generated ID |
| user | User | Passenger (FK) |
| flight | Flight | Booked flight (FK) |
| bookingDate | LocalDate | Date of booking |
| seatNumber | String | e.g. 12A |

### Route
| Field | Type | Description |
|---|---|---|
| id | Long | Auto-generated ID |
| origin | String | Origin city |
| destination | String | Destination city |
| preferredTime | String | e.g. 08:30 |

---

## 📬 Email Features

- **Forgot Password**: Sends a reset link to the registered email
- **Booking Confirmation**: Email sent on successful booking (via Gmail SMTP)

> ⚠️ For Gmail, generate an **App Password** from your Google Account settings and use it as `MAIL_PASSWORD`.

---

## 👨‍💻 Author

**Shivam**  
GitHub: [@Shivam461221](https://github.com/Shivam461221)
