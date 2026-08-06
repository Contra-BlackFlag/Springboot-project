# ClinicConnect — Multi-Clinic Appointment & Scheduling Platform

ClinicConnect is a full-stack doctor discovery, schedule management, conflict-free appointment booking, and waitlist platform built with **Spring Boot 3** and **React (Vite)**.

---

## 🚀 Quick Start Guide

### Prerequisites
- **Java 17+**
- **Node.js 18+** & **npm**

---

### Step 1: Start the Spring Boot Backend

```bash
cd clinic-connect/backend

# Build & run using Maven
../../apache-maven-3.9.6/bin/mvn spring-boot:run
```
- **Backend API**: `http://localhost:8080/api`
- **H2 DB Console**: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:clinicdb`, User: `sa`, Password: empty)

*Note: To run with a live MySQL instance instead of H2, pass `--spring.profiles.active=mysql`.*

---

### Step 2: Start the React Frontend

```bash
cd clinic-connect/frontend

# Install dependencies (if not installed)
npm install

# Start Vite dev server
npm run dev
```
- **Frontend App**: `http://localhost:5173`

---

## 🔑 Demo Login Credentials

The application auto-seeds sample data on first run:

| Role | Email | Password | Features |
|---|---|---|---|
| **Patient** | `rahul@gmail.com` | `patient123` | Search doctors, view real-time slots, book appointments, join waitlist |
| **Doctor** | `dr.sharma@clinicconnect.com` | `doctor123` | Define availability slots in bulk, manage appointment statuses |
| **Admin** | `admin@clinicconnect.com` | `admin123` | Approve new doctor/clinic registrations, platform stats |

---

## 🛠️ Tech Stack & Key Features
- **Backend**: Java 17, Spring Boot 3, Spring Data JPA, H2 / MySQL Driver, Jakarta Validation.
- **Frontend**: React 18, Vite, Custom Modern CSS (Glassmorphism & Responsive Layout).
- **Concurrency Protection**: DB Pessimistic Write Locking (`PESSIMISTIC_WRITE`) preventing double booking on simultaneous slot requests.
- **Waitlist Engine**: Auto-promotion & notification when appointment cancellations occur.
