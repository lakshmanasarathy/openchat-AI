# OpenChat AI

OpenChat AI is a full-stack AI chat application built with Spring Boot and vanilla HTML, CSS, and JavaScript. It provides account registration with email OTP verification, JWT-based authentication, a protected chat interface, and responses generated through Google GenAI using Spring AI.

## Features

- User registration with full name, email, and password validation
- BCrypt password hashing
- Six-digit OTP email verification with a five-minute expiry
- OTP resend support
- JWT login and protected API routes
- Authenticated AI chat endpoint
- Google GenAI chat responses through Spring AI
- Responsive chat UI with suggested prompts
- Browser-side JWT storage and logout
- MySQL persistence through Spring Data JPA

## Technology Stack

| Area | Technology |
| --- | --- |
| Backend | Java 17, Spring Boot 4.1.1, Spring MVC |
| AI | Spring AI 2.0.0, Google GenAI |
| Security | Spring Security, JJWT 0.12.6, BCrypt |
| Database | MySQL, Spring Data JPA/Hibernate |
| Email | Spring Mail (SMTP) |
| Frontend | HTML5, CSS3, vanilla JavaScript |
| Build | Maven Wrapper |
| Containerization | Docker, multi-stage Maven build |

## Application Flow

1. A user registers through `POST /users/register`.
2. The application creates an unverified MySQL user and sends a six-digit OTP by email.
3. The user submits the OTP through `POST /users/verify-otp`.
4. On successful verification, the account is marked verified.
5. The user signs in through `POST /users/login` and receives a JWT.
6. The browser stores the JWT in `localStorage`.
7. The browser sends `Authorization: Bearer <token>` with requests to protected endpoints.
8. `POST /api/chat` sends the user's message to Google GenAI and returns the generated response.

## Prerequisites

- Java 17 or newer
- Maven 3.9+ or the included Maven Wrapper
- MySQL 8+ (or a compatible MySQL server)
- A Google GenAI API key
- An SMTP email account for OTP delivery
- Docker, optionally, for containerized deployment

## Database Setup

Create an application database in MySQL:

```sql
CREATE DATABASE openchat_ai;
```

Hibernate uses `spring.jpa.hibernate.ddl-auto=update`, so the `users` and `email_otp` tables should be created or updated automatically when the application starts.

## Configuration

Update `src/main/resources/application.properties` before starting the application.

```properties
spring.application.name=openchat-ai
server.port=8081

# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/openchat_ai?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
logging.level.org.hibernate.SQL=DEBUG
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect

# JWT: use a Base64-encoded HMAC key
jwt.secret=YOUR_BASE64_ENCODED_SECRET
jwt.expiration=86400000

# SMTP
spring.mail.host=YOUR_SMTP_HOST
spring.mail.port=587
spring.mail.username=YOUR_SMTP_USERNAME
spring.mail.password=YOUR_SMTP_PASSWORD
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Google GenAI
spring.ai.model.chat=google-genai
spring.ai.google.genai.api-key=YOUR_GOOGLE_GENAI_API_KEY
spring.ai.google.genai.chat.model=gemini-2.0-flash
```

The current frontend sends API requests to `http://localhost:8081`. If the server port or host is changed, update the `API_URL` values in:

- `src/main/resources/static/js/login.js`
- `src/main/resources/static/js/register.js`
- `src/main/resources/static/otp.html`
- `src/main/resources/static/js/chat.js` only if the chat API base or route changes

### JWT Secret

`jwt.secret` must contain a Base64-encoded key that is at least 256 bits. Generate one with OpenSSL:

```bash
openssl rand -base64 32
```

Copy the generated value directly into `jwt.secret`.

### SMTP Example

For Gmail, use an SMTP app password rather than your normal account password:

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=YOUR_GMAIL_APP_PASSWORD
```

The exact SMTP configuration depends on the email provider.

### Google GenAI

Create an API key in Google AI Studio and set it as `spring.ai.google.genai.api-key`. The chat model value must be a model available to that key, for example `gemini-2.0-flash`.

## Run Locally

### Using Maven Wrapper on Linux or macOS

```bash
./mvnw spring-boot:run
```

### Using Maven Wrapper on Windows

```bash
mvnw.cmd spring-boot:run
```

Open:

- Application: http://localhost:8081
- Login: http://localhost:8081/login.html
- Registration: http://localhost:8081/register.html
- OTP verification: http://localhost:8081/otp.html

The chat page is available at http://localhost:8081/index.html, but an authenticated JWT is required to call the chat API.

## Build and Test

```bash
./mvnw clean test
./mvnw clean package
java -jar target/openchat-ai-0.0.1-SNAPSHOT.jar
```

On Windows, replace `./mvnw` with `mvnw.cmd`.

## Docker

Build the image:

```bash
docker build -t openchat-ai .
```

Run it with environment-variable overrides:

```bash
docker run --name openchat-ai \
  -p 8081:8081 \
  -e SERVER_PORT=8081 \
  -e SPRING_DATASOURCE_URL='jdbc:mysql://host.docker.internal:3306/openchat_ai?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC' \
  -e SPRING_DATASOURCE_USERNAME='YOUR_MYSQL_USERNAME' \
  -e SPRING_DATASOURCE_PASSWORD='YOUR_MYSQL_PASSWORD' \
  -e JWT_SECRET='YOUR_BASE64_ENCODED_SECRET' \
  -e JWT_EXPIRATION=86400000 \
  -e SPRING_MAIL_HOST='smtp.gmail.com' \
  -e SPRING_MAIL_PORT=587 \
  -e SPRING_MAIL_USERNAME='YOUR_SMTP_USERNAME' \
  -e SPRING_MAIL_PASSWORD='YOUR_SMTP_PASSWORD' \
  -e SPRING_AI_GOOGLE_GENAI_API_KEY='YOUR_GOOGLE_GENAI_API_KEY' \
  -e SPRING_AI_GOOGLE_GENAI_CHAT_MODEL='gemini-2.0-flash' \
  openchat-ai
```

The Dockerfile currently exposes port `8080`, while `application.properties` uses port `8081`. The run command overrides the server port and publishes `8081:8081`, so it is consistent with the frontend API URLs.

For a MySQL container, attach both containers to the same Docker network and use the MySQL container name as the datasource host instead of `host.docker.internal`.

## API Reference

Public endpoints:

| Method | Endpoint | Request body | Response |
| --- | --- | --- | --- |
| `POST` | `/users/register` | `{ "fullName": "Jane Doe", "email": "jane@example.com", "password": "password123" }` | Plain-text registration result |
| `POST` | `/users/verify-otp` | `{ "email": "jane@example.com", "otp": "123456" }` | Plain-text verification result |
| `POST` | `/users/resend-otp` | `{ "email": "jane@example.com" }` | Plain-text resend result |
| `POST` | `/users/login` | `{ "email": "jane@example.com", "password": "password123" }` | `{ "message", "token", "email", "fullName" }` |

Protected endpoints:

| Method | Endpoint | Authorization | Request body | Response |
| --- | --- | --- | --- | --- |
| `GET` | `/users/profile` | `Bearer <JWT>` | None | User ID, name, email, role, and creation time |
| `POST` | `/api/chat` | `Bearer <JWT>` | `{ "message": "Explain REST APIs" }` | `{ "reply": "..." }` |

Examples:

```bash
curl -X POST http://localhost:8081/users/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"jane@example.com","password":"password123"}'
```

```bash
curl -X POST http://localhost:8081/api/chat \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer YOUR_JWT' \
  -d '{"message":"Explain REST APIs with an example"}'
```

### Validation Rules

- Full name: required
- Email: required and must match a valid email format
- Password: required and at least eight characters
- OTP: exactly six numeric digits
- OTP validity: five minutes

## Project Structure

```text
src/main/java/com/openchat/
├── config/          # Spring Security and password encoder configuration
├── controller/      # Authentication, user, and chat REST endpoints
├── dto/             # Login and registration request/response objects
├── entity/          # JPA User and EmailOtp entities
├── exception/       # Global REST exception handling
├── repository/      # Spring Data JPA repositories
├── security/        # JWT generation and request authentication filter
└── service/         # Registration, OTP, mail, authentication, and chat logic

src/main/resources/
├── application.properties
└── static/
    ├── css/         # Shared page styles
    ├── js/          # Login, registration, OTP, and chat behavior
    ├── index.html   # Chat interface
    ├── login.html
    ├── register.html
    └── otp.html
```

## Security Notes

- Never commit real database passwords, SMTP credentials, JWT secrets, or Google API keys.
- The JWT is stored in browser `localStorage`; use HTTPS and appropriate content-security protections in production.
- CSRF is disabled because the API uses stateless JWT authentication.
- CORS is permissive for the authentication controllers (`*`) in the current implementation.
- OTPs are stored in plain text in the `email_otp` table in the current implementation.
- Production deployment should replace direct property values with secret/environment management, add rate limiting, and add stronger OTP and login abuse controls.

## Troubleshooting

### Application fails to start

- Confirm MySQL is running and `openchat_ai` exists.
- Verify the MySQL username and password.
- Verify `jwt.secret` is valid Base64 and represents a sufficiently strong signing key.
- Confirm Java 17 is installed and used by Maven.

### OTP email is not received

- Verify SMTP host, port, username, and password.
- Check spam or junk folders.
- For Gmail or similar providers, use an app-specific password and verify account security settings.
- Review Spring application logs for SMTP connection errors.

### Chat request is unauthorized

- Confirm that the account is registered and verified.
- Confirm that login completed successfully and the JWT exists in `localStorage`.
- Send the token exactly as `Authorization: Bearer <JWT>`.
- Confirm the token has not expired; the default expiry is 24 hours (`86400000` milliseconds).

### Chat request fails

- Verify the Google GenAI API key and model name.
- Check the Spring application logs for API, quota, or model configuration errors.
- Confirm the chat endpoint is running on the configured port.

## License

No license file is currently included in this repository. Contact the maintainer before reuse or redistribution.
