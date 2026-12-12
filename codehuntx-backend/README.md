# CodeHuntX Backend (Spring Boot 3 + MongoDB)

This is the converted **Spring Boot 3.3 (Java 17/21)** backend for **CodeHuntX**, replacing the original Node.js/Express service with 100% API contract and database compatibility.

---

## 🚀 Key Features & Architectural Mapping

1. **Authentication & Session (`/user/*`)**:
   - Spring Security 6 stateless JWT architecture.
   - Dual-token retrieval: supports HTTP-only Cookie (`token`) and `Authorization: Bearer <token>` header.
   - Redis-backed token revocation / blocklist on logout.
   - Google OAuth2 authentication flow with redirect back to `http://localhost:5173/login-success?token={token}`.
   - Role-Based Access Control (`USER`, `ADMIN`).

2. **Problem Management (`/problem/*`)**:
   - MongoDB documents for Problems with embedded test cases and starter codes.
   - Automated reference solution pre-verification using Judge0 before saving problems.
   - Filterable problem summaries (`getAllProblem`) and solved status tracking.

3. **Code Execution Engine (`/submission/*`)**:
   - Integrated with RapidAPI Judge0 Batch API.
   - Base64 encoding/decoding of source code, input (stdin), target, and expected output.
   - Asynchronous polling until all test cases complete.
   - Automatic record creation and user solved problems tracking.

4. **Cloudinary Video Solutions (`/video/*`)**:
   - Secure signed uploads for direct client video uploads.
   - Backend resource verification and automated video thumbnail generation.

5. **AI Doubt Solver (`/ai/*`)**:
   - Direct integration with Google Gemini 1.5 Flash.
   - Pre-configured DSA tutor prompt with problem context, hints, and debugging guidelines.

---

## 🛠️ Requirements & Setup

- **Java**: 17+ (compatible with JDK 17, 21, and 24 via Lombok `1.18.38` configured in `pom.xml`)
- **Build Tool**: Maven 3.9+
- **MongoDB**: Local MongoDB or MongoDB Atlas cluster URI
- **Redis**: Redis instance for JWT blocklist

### Environment Configuration

`application.yml` automatically imports a local `.env` file (via `spring.config.import` from either `codehuntx-backend/.env` or the repo root), so you can configure everything in one file without setting terminal variables every time.

1. Copy `.env.example` to `.env` inside `codehuntx-backend/`:
   ```powershell
   Copy-Item .env.example .env
   ```
2. Fill in your values in `.env` (`PORT`, `DB_CONNECT_STRING`, `JWT_KEY`, `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASS`, `JUDGE_KEY`, `CLOUDINARY_*`, `GEMINI_KEY`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `FRONTEND_URL`).

Alternatively, you can export environment variables in your PowerShell session or IDE Run Configuration:

```powershell
$env:DB_CONNECT_STRING="mongodb+srv://..."
$env:JWT_KEY="your_32_character_long_secret_key"
$env:REDIS_PASS="your_redis_password"
$env:JUDGE_KEY="your_rapidapi_key"
$env:CLOUDINARY_CLOUD_NAME="..."
$env:CLOUDINARY_API_KEY="..."
$env:CLOUDINARY_API_SECRET="..."
$env:GEMINI_KEY="..."
$env:GOOGLE_CLIENT_ID="..."
$env:GOOGLE_CLIENT_SECRET="..."
```

### Running the Backend

Run any of the following from the `codehuntx-backend` directory:

1. **Packaged JAR (recommended / fastest startup):**
   Build the executable JAR (needed initially or after Java code changes):
   ```powershell
   mvn clean package -DskipTests
   ```
   Start the server:
   ```powershell
   java -jar target\codehuntx-backend-0.0.1-SNAPSHOT.jar
   ```

2. **Maven Spring Boot plugin (`clean spring-boot:run`):**
   ```powershell
   mvn clean spring-boot:run
   ```
   *(Use `clean` before `spring-boot:run` to avoid stale `target\classes` issues, or add `-o` for offline mode once dependencies are cached.)*

   > **Note (Windows if `mvn` is not in `PATH`):** If PowerShell reports `mvn : The term 'mvn' is not recognized`, invoke the Maven wrapper distribution directly or add its `bin` folder to `PATH`:
   > ```powershell
   > & "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.6-bin\3311e1d4\apache-maven-3.9.6\bin\mvn.cmd" clean spring-boot:run
   > ```

3. **IDE (IntelliJ IDEA / Eclipse / VS Code):**
   Run or debug the `CodeHuntXApplication.java` main class.

The server starts by default on port `3000` (`http://localhost:3000`) to match the React frontend (`day13 frontend`, running on `http://localhost:5173`).

backend :
java -jar target\codehuntx-backend-0.0.1-SNAPSHOT.jar