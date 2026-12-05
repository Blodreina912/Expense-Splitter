# Expense Splitter

A full-stack app for splitting shared costs on trips, in flats and across teams.

> **Status:** Built a full-stack expense splitting app (React, Spring Boot, PostgreSQL) with JWT auth, three split types and a heap-based debt simplification algorithm..

![Dashboard](screenshot.png)

![Dashboard](screenshot.png)

## Why

Someone pays for dinner, someone else books the cab, and by the end of the trip nobody knows who owes what. Expense Splitter keeps the running total and suggests how to settle it.

## Features

- [ ] Sign up and log in with JWT
- [ ] Create groups and add members
- [ ] Split expenses equally, by exact amount or by percentage
- [ ] See each member's balance
- [ ] Settle up with simplified debts
- [ ] Browse expense history

**Later:** spending charts, invite links, CSV export, UPI payment links.

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | React |
| Backend | Java, Spring Boot |
| Database | PostgreSQL |
| Auth | JWT |
| Local setup | Docker Compose |

## Architecture

```
React UI  --REST/JSON-->  Spring Boot API  --JPA-->  PostgreSQL
```

## Project structure

```
expense-splitter/
├── backend/src/main/java/com/splitter/
│   ├── auth/
│   ├── group/
│   ├── expense/
│   └── settlement/
├── frontend/src/
│   ├── pages/
│   ├── components/
│   └── api/
├── docker-compose.yml
└── README.md
```

## Getting started



**You need:** JDK 17+, Maven, a current Node.js LTS release and Docker.

```bash
git clone https://github.com/Blodreina912/expense-splitter.git
cd expense-splitter
cp .env.example .env        # fill in your values
docker compose up -d db
```

Backend (from the repo root):

```bash
set -a; source .env; set +a
cd backend
mvn spring-boot:run
```

Frontend (in a second terminal):

```bash
cd frontend
npm install
npm run dev
```

## Environment variables

| Name | Purpose |
|---|---|
| `SPRING_DATASOURCE_URL` | e.g. `jdbc:postgresql://localhost:5432/splitter` |
| `SPRING_DATASOURCE_USERNAME` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | Database password |
| `JWT_SECRET` | Long random string for signing tokens |

## Planned API

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Create an account |
| POST | `/api/auth/login` | Get a token |
| GET, POST | `/api/groups` | List or create groups |
| POST | `/api/groups/{id}/members` | Add a member |
| GET, POST | `/api/groups/{id}/expenses` | List or add expenses |
| GET | `/api/groups/{id}/balances` | Member balances |
| GET | `/api/groups/{id}/settlements/suggested` | Suggested payments |
| POST | `/api/groups/{id}/settlements` | Record a payment |

## Data model

`users`, `groups`, `group_members`, `expenses`, `expense_splits`, `settlements`

## How settling up works

1. Work out each member's net balance.
2. Match the person who owes the most with the person owed the most.
3. Record that payment, update both balances and repeat until everyone is at zero.

This needs at most n−1 payments for n people, though it isn't always the theoretical minimum. Money is stored without floating point.

## Tests

```bash
cd backend && mvn test
```

## License

MIT. See `LICENSE`.
