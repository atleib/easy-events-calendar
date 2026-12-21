# Easy Events

[![CI](https://github.com/atleib/easy-events-calendar/actions/workflows/ci.yml/badge.svg)](https://github.com/atleib/easy-events-calendar/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A personal calendar app with a **Spring Boot** REST API, an installable **Angular** web app (PWA), and a **JavaFX** desktop client, all sharing one backend.

**Live:** https://easyevents.amjadtleib.com

## Background

Originally built as a team class project at UTSA (original repo: [KevWin717/Calendar](https://github.com/KevWin717/Calendar)),
where I was the primary developer. Rebuilt independently with Spring Boot, Angular and PostgreSQL.
The original JavaFX version is kept in [`legacy-javafx/`](legacy-javafx/).

The rebuild replaced the original's plain-text files with a real backend:

- Users and events live in PostgreSQL instead of `.txt` files.
- Passwords are hashed with BCrypt instead of stored in plain text.
- Login returns a signed JWT, and each user can only see their own events.
- The same API serves the website, the installable web app and the desktop app.

## Features

- Register, log in and log out
- Month calendar with events per day; add and delete events
- List of all upcoming (and optionally past) events
- Installable on phones and desktops as a Progressive Web App
- Desktop client built on the original Scene Builder (FXML) screens

## Tech stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Security (JWT), Spring Data JPA, PostgreSQL (H2 for local development) |
| Web | Angular 21, TypeScript, signals, standalone components, service worker (PWA) |
| Desktop | JavaFX 21, FXML, Java `HttpClient`, Jackson |
| Infrastructure | AWS EC2, Route 53, Docker, Docker Compose, Caddy (automatic HTTPS via Let's Encrypt) |
| CI/CD | GitHub Actions, protected `main` branch, pull-based deployment with a systemd timer |

## Architecture

```
                    easyevents.amjadtleib.com (Route 53)
                                 │ HTTPS
                                 ▼
 ┌──────────────────────────── AWS EC2 (Docker Compose) ────────────────────────────┐
 │                                                                                  │
 │   Caddy  ──▶  Spring Boot (API + Angular files)  ──▶  PostgreSQL (Docker volume) │
 │   TLS, gzip,                                                                     │
 │   holds requests during restarts                                                 │
 └──────────────────────────────────────────────────────────────────────────────────┘
        ▲                                      ▲
  Browser / installed PWA               JavaFX desktop app
```

The website and the API are served from the same origin, so no CORS configuration is needed.

## Project layout

```
easy-events-calendar/
├── backend/             Spring Boot REST API
├── frontend/            Angular web app (PWA)
├── desktop/             JavaFX client (same FXML screens as the original)
├── legacy-javafx/       Original student version (JavaFX + .txt file storage)
├── scripts/
│   ├── deploy.sh                Rebuilds and restarts the app on the server
│   ├── auto-deploy.sh           Pull-based deploy: deploys new commits on main once CI passes
│   └── install-auto-deploy.sh   One-time server setup for auto-deploy
├── deploy/systemd/      Service and timer that run auto-deploy every 2 minutes
├── .github/workflows/   CI: backend tests, frontend build, desktop build
├── Dockerfile           Builds the Angular site and the API into one image
├── docker-compose.yml   PostgreSQL + app + Caddy
└── Caddyfile            Reverse proxy and HTTPS
```

## API

| Method | Path | Auth | Body / params |
|---|---|---|---|
| POST | `/api/auth/register` | none | `{username, password, displayName, email}` → `{token, user}` |
| POST | `/api/auth/login` | none | `{username, password}` → `{token, user}` |
| GET | `/api/auth/me` | Bearer | → `{username, displayName, email}` |
| GET | `/api/events?from=YYYY-MM-DD&to=YYYY-MM-DD` | Bearer | `from`/`to` optional; sorted by date, then time |
| POST | `/api/events` | Bearer | `{date: "2026-11-20", time: "14:30", description, notes?}` |
| PUT | `/api/events/{id}` | Bearer | same as POST |
| DELETE | `/api/events/{id}` | Bearer | → 204 |
| GET | `/api/health` | none | → `{status: "UP"}` |

Errors are returned as `{"message": "..."}`.

## Run it locally

Requires **JDK 21**, **Maven 3.9+** and **Node 20.19+ or 22+**.

**API** (dev profile: file-based H2 database, seeded user `admin` / `admin`):

```bash
cd backend
mvn spring-boot:run          # http://localhost:8080/api/health
```

The H2 console is at http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/easy-events-dev`).

**Website** (second terminal; `/api` calls are proxied to port 8080):

```bash
cd frontend
npm install
npm start                    # http://localhost:4200
```

**Desktop app** (third terminal):

```bash
cd desktop
mvn javafx:run
# Against the live server:
mvn javafx:run -Djavafx.run.jvmArgs="-Dapi.url=https://easyevents.amjadtleib.com"
```

**Tests:** `cd backend && mvn test` covers registration, duplicate users, bad logins, unauthenticated access, and creating, listing and deleting events.

**Eclipse / Scene Builder:** import `backend` and `desktop` with *File → Import → Existing Maven Projects*. The FXML screens are in `desktop/src/main/resources/application/view/`.

## CI/CD

**Continuous integration.** Every pull request into `main` runs three GitHub Actions jobs: `backend` (`mvn verify`, including tests), `frontend` (production Angular build) and `desktop` (`mvn package`). `main` is protected: changes go through pull requests, and force pushes and deletions are blocked.

**Pull-based deployment.** The server deploys itself, so nothing outside has to reach into it (no deploy keys, no inbound SSH from CI):

1. A systemd timer runs `scripts/auto-deploy.sh` every 2 minutes.
2. If `main` has a new commit, it asks GitHub whether that commit's `backend`, `frontend` and `desktop` checks passed.
3. If they did, it updates the code and runs `scripts/deploy.sh`: build the new image while the old one keeps serving, restart the app (Caddy holds requests meanwhile), wait for the health check, and clean up old images.
4. Commits whose checks failed are never deployed.

Useful commands on the server:

```bash
journalctl -u easy-events-deploy -f          # watch deploys
sudo systemctl start easy-events-deploy      # deploy now instead of waiting
```

## Self-hosting

Any Linux server with Docker works.

1. Point a domain's **A record** at the server's IP.
2. Install Docker, Docker Compose and Git, then:
   ```bash
   git clone https://github.com/atleib/easy-events-calendar.git
   cd easy-events-calendar
   cp .env.example .env       # set DOMAIN, DB_PASSWORD and JWT_SECRET (openssl rand -hex 32)
   docker compose up -d --build
   ```
3. Optional, to deploy new commits automatically: `sudo bash scripts/install-auto-deploy.sh`

Caddy obtains and renews the HTTPS certificate automatically. Never commit `.env`; it holds the database password and the key that signs login tokens.

## Install as an app

- **Phone or desktop (PWA):** open the site, then use the browser's install option (Chrome/Edge address bar, *Add to Home screen* on Android, *Share → Add to Home Screen* on iPhone).
- **Desktop installer (JavaFX):** `cd desktop && mvn package` builds `target/easy-events-desktop-1.0.0-all.jar`, which `jpackage` can turn into a native installer (`--main-class application.Launcher`). Build it on each OS you want to support.

## Roadmap

- Share events with other users, with accept/decline
- Real-time notifications for shares and responses
- Automatic logout after inactivity
- Flyway database migrations and Testcontainers-based tests
- Managed login with Amazon Cognito
- Infrastructure as code with Terraform, and a move to a serverless AWS architecture (Lambda, API Gateway, RDS, S3 + CloudFront)

## License

The code in this repository is released under the [MIT License](LICENSE), **except for the `legacy-javafx/` folder**.

`legacy-javafx/` contains the original UTSA class project, written together with other students. It is included for reference only and is not covered by the MIT License.
