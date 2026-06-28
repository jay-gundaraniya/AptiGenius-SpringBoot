# AptiGenius — AI-Powered Aptitude Learning Platform

AptiGenius is a modern, state-of-the-art aptitude assessment platform designed to help students optimize their preparation through interactive practice tests and AI-driven performance tracking. The system features a responsive React dashboard, a robust Spring Boot backend, and a PostgreSQL database.

---

## Key Features

- **Practice & Assessment Modes**: Access dynamic, procedurally generated questions in **Quantitative**, **Logical**, and **Verbal** categories.
- **AI Readiness Analytics**: Tracks user performance trends, identifies weaknesses, calculates readiness levels, and generates personalized recommendations.
- **Admin Dashboard**: Offers admin controls to track student analytics, overview global test results, view weekly activities, and manage question lists (CRUD).
- **Secure Authentication**: Implements JWT-based secure sessions, role-based authorization (Students/Admins), and password encryption (BCrypt).

---

## Tech Stack

### Frontend
- **Framework**: React 19 (built with Vite)
- **Styling**: TailwindCSS & Vanilla CSS
- **Visualization**: Chart.js & React-Chartjs-2
- **Icons**: Lucide React

### Backend
- **Framework**: Spring Boot 3.4
- **Language**: Java 21
- **Database ORM**: Spring Data JPA / Hibernate
- **Security**: Spring Security & JJWT (JSON Web Token)
- **Tooling**: Lombok, Maven

### Database
- **Engine**: PostgreSQL 18

---

## System Requirements

- **Java Development Kit (JDK)**: Version 21 or higher
- **PostgreSQL**: Version 18 or higher (listening on port `5432`)
- **Node.js**: Version 18 or higher

---

## Setup & Running the Application

### 1. Database Setup
1. Open your PostgreSQL console or client (e.g., pgAdmin, psql).
2. Create a database named `aptigenius`:
   ```sql
   CREATE DATABASE aptigenius;
   ```
3. The backend is configured by default to connect to PostgreSQL using:
   - **Host**: `localhost:5432`
   - **Username**: `postgres`
   - **Password**: `postgres`
   
   *(If you need to change these credentials, update the settings in `server/src/main/resources/application.yml`)*.

### 2. Launching the Backend (Spring Boot)
1. Open a terminal and navigate to the `server` directory:
   ```bash
   cd server
   ```
2. Run the application using the Maven wrapper:
   ```bash
   # Windows
   .\mvnw.cmd spring-boot:run

   # macOS / Linux
   ./mvnw spring-boot:run
   ```
3. The server starts on **http://localhost:5000** and will automatically seed the database with **200 initial questions** if it is empty.

### 3. Launching the Frontend (React + Vite)
1. Open a second terminal and navigate to the `client` directory:
   ```bash
   cd client
   ```
2. Install npm dependencies:
   ```bash
   npm install
   ```
3. Run the development server:
   ```bash
   npm run dev
   ```
4. Access the application in your browser at **http://localhost:5173**.

---

## Core API Endpoints

### Authentication (`/api/auth`)
- `POST /api/auth/signup` - Register a new account.
- `POST /api/auth/login` - Authenticate credentials and return token.
- `GET /api/auth/me` - Fetch details of current authenticated user.
- `PUT /api/auth/profile` - Update user account details (password/name).
- `GET /api/auth/users` (Admin only) - List all registered users.
- `GET /api/auth/users/:id` (Admin only) - Retrieve a specific user's info and attempt history.
- `DELETE /api/auth/users/:id` (Admin only) - Remove a user.

### Question Management (`/api/questions`)
- `GET /api/questions/random` - Retrieve random questions matching optional `category` and `difficulty` filters.
- `GET /api/questions/all` (Admin only) - List all questions in database.
- `POST /api/questions` (Admin only) - Add a new question.
- `PUT /api/questions/:id` (Admin only) - Edit a question.
- `DELETE /api/questions/:id` (Admin only) - Delete a question.

### Test Results (`/api/results`)
- `POST /api/results/submit` - Save a completed test attempt.
- `GET /api/results/my-results` - Fetch history of the current user.
- `GET /api/results/stats` - Fetch overall scores, weakest topic, and test trends.
- `GET /api/results/ai-readiness` - Calculate readiness levels, topic progress, and advice.
- `GET /api/results/all` (Admin only) - List all student test results.
- `GET /api/results/overview` (Admin only) - Fetch dashboard metric summaries.
- `GET /api/results/students-stats` (Admin only) - Retrieve structured performance summaries for all students.
