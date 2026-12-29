# OpenChat AI

OpenChat AI is a full-stack AI chat application built with Spring Boot and HTML, CSS, and JavaScript. It provides account registration with email OTP verification, JWT-based authentication, a protected chat interface, and responses generated through Google GenAI using Spring AI.

## Features

- User registration with full name, email, and password validation
- BCrypt password hashing
- Six-digit OTP email verification with a five-minute expiry
- OTP resend support
- JWT login and protected API routes
- Authenticated AI chat endpoint
- Google GeminiAI chat responses through Spring AI
- Responsive chat UI with suggested prompts
- Browser-side JWT storage and logout
- MySQL persistence through Spring Data JPA

## Technology Stack

| Area | Technology |
| --- | --- |
| Backend | Java 17, Spring Boot 4.1.1, Spring MVC |
| AI | Spring AI 2.0.0, Google GeminiAI |
| Security | Spring Security, JJWT 0.12.6, BCrypt |
| Database | MySQL, Spring Data JPA/Hibernate |
| Email | Spring Mail (SMTP) |
| Frontend | HTML5, CSS3, JavaScript |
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
