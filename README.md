# 校园二手交易平台

Campus Second-hand Trading Platform

## Tech Stack

| Category  | Technology                        |
| --------- | --------------------------------- |
| Frontend  | Vue 3 + Element Plus              |
| Backend   | Spring Boot 3 + MyBatis Plus      |
| Database  | MySQL 8.0                         |
| Cache     | Redis 7.0                         |
| Message   | RabbitMQ 3.12                     |

## Quick Start

### 1. Start Infrastructure Services

```bash
docker-compose up -d
```

### 2. Start Backend

```bash
cd server
mvn spring-boot:run
```

### 3. Start Frontend

```bash
cd web
npm install
npm run dev
```

## Access URLs

| Service      | URL                          |
| ------------ | ---------------------------- |
| Frontend     | http://localhost:5173        |
| Backend API  | http://localhost:8080        |
| RabbitMQ UI  | http://localhost:15672       |

## Default Accounts

| Role       | Username | Password |
| ---------- | -------- | -------- |
| Admin      | admin    | 123456   |
| Regular    | user     | 123456   |

## Project Structure

```
campus-trade-platform/
├── docker-compose.yml
├── .env
├── server/              # Spring Boot backend
├── web/                 # Vue 3 frontend
└── sql/                 # Database init scripts
```
