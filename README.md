# 💻 CodeHuntX – Full Stack Coding Practice Platform

An interactive AI-powered coding platform where developers can practice DSA, execute multi-language code in real time, watch video editorials, and receive intelligent AI debugging and optimization guidance.

## ✨ Features

- **🧠 AI-Powered Doubt Solver (`Gemini AI`)**
  - Context-aware hints, debugging help, and complexity/logic optimization tailored to the current problem.
- **⚡ Real-Time Code Execution (`Judge0`)**
  - Multi-language compilation and execution via RapidAPI Judge0 Batch API.
  - Custom test case runs and full hidden test case submissions with instant results.
- **🔐 Stateless Auth & OAuth2 (`Spring Security 6`)**
  - JWT authentication supporting HTTP-only cookies and `Authorization: Bearer` headers.
  - Google OAuth2 login flow and role-based access control (`USER`, `ADMIN`).
- **🚀 Redis Token Revocation**
  - Redis-backed JWT blocklist for secure logout and session invalidation.
- **🎥 Video Editorials (`Cloudinary`)**
  - Signed video uploads, resource verification, and automated thumbnail generation.

## 🛠 Tech Stack

- **Frontend:** React 19, Vite, Tailwind CSS, DaisyUI, Redux Toolkit, Monaco Editor (`day13 frontend/`)
- **Backend:** Java 17+, Spring Boot 3.3, Spring Security 6, Spring Data MongoDB, Spring Data Redis (`codehuntx-backend/`)
- **Database:** MongoDB
- **Integrations:** Judge0 API, Redis, Cloudinary, Google Gemini AI, JWT, Google OAuth2

## 📦 Installation & Setup

### 1. Clone the repository
```bash
git clone https://github.com/surajpal9440/CodeHuntX..git
cd codehuntx-main
```

### 2. Run the Java Backend (`codehuntx-backend/`)
```powershell
cd codehuntx-backend
Copy-Item .env.example .env
```
Fill in your environment variables in `codehuntx-backend/.env` (automatically loaded by `application.yml`).

Then build and run with Maven:
```powershell
mvn clean package -DskipTests
java -jar target\codehuntx-backend-0.0.1-SNAPSHOT.jar
```
Or run directly via Spring Boot:
```powershell
mvn clean spring-boot:run
```
The backend runs on `http://localhost:3000`. See [codehuntx-backend/README.md](codehuntx-backend/README.md) for Windows Maven wrapper and IDE instructions.

### 3. Run the React Frontend (`day13 frontend/`)
In a second terminal:
```powershell
cd "day13 frontend"
npm install
npm run dev
```
The frontend runs on `http://localhost:5173`.

## 🚀 Future Improvements

- 🏆 Contest Mode
- 📊 User Progress Analytics
- 🌍 Leaderboard System
- 🤖 Advanced AI Debugging
- 🧪 Interview Simulation Mode

## 📄 License

This project is licensed under the MIT License.
