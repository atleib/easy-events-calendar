# Easy Events: Spring Boot + Angular + JavaFX

## Background

Originally built as a team class project at UTSA (original repo: [KevWin717/Calendar](https://github.com/KevWin717/Calendar)),
where I was the primary developer. Rebuilt independently with Spring Boot, Angular and PostgreSQL.
The original JavaFX version is kept in [`legacy-javafx/`](legacy-javafx/).

## Project layout

The app is built as three parts that use one backend:

```
easy-events-calendar/
├── backend/    Spring Boot 3.5 REST API (Java 21, JPA, Spring Security + JWT)
├── frontend/   Angular 21 website, installable as an app (PWA)
├── desktop/    The original JavaFX screens (same FXML), now calling the API
├── legacy-javafx/  Original student version (JavaFX + .txt file storage)
├── Dockerfile          builds the Angular site and the API into one image
├── docker-compose.yml  Postgres + app + Caddy (HTTPS on your domain)
└── Caddyfile
```

```
 Browser / installed PWA ─┐
                          ├──HTTPS──▶  Spring Boot  ──▶  PostgreSQL (prod) / H2 (dev)
 JavaFX desktop app ──────┘           /api/**  +  Angular files
```

## What changed from the .txt version

| Before | Now |
|---|---|
| `data/users.txt`, passwords stored in plain text | `app_users` table with BCrypt-hashed passwords |
| `data/events/<user>.txt` | `events` table, and each user can only see their own events |
| Login done by looping through the file | `POST /api/auth/login` returns a JWT (valid for 7 days) |
| Delete matched the whole text line | `DELETE /api/events/{id}` |
| Time typed as `02:30pm` | Web uses a time picker. Desktop accepts `02:30pm`, `2:30 pm`, or `14:30` |

## API

| Method | Path | Auth | Body / params |
|---|---|---|---|
| POST | `/api/auth/register` | none | `{username, password, displayName, email}` → `{token, user}` |
| POST | `/api/auth/login` | none | `{username, password}` → `{token, user}` |
| GET | `/api/auth/me` | Bearer | → `{username, displayName, email}` |
| GET | `/api/events?from=YYYY-MM-DD&to=YYYY-MM-DD` | Bearer | from/to are optional. Results are sorted by date, then time |
| POST | `/api/events` | Bearer | `{date: "2026-11-20", time: "14:30", description, notes?}` |
| PUT | `/api/events/{id}` | Bearer | same as POST |
| DELETE | `/api/events/{id}` | Bearer | → 204 |

Every error comes back as `{"message": "..."}`.

---

## 1. Run it locally

You need **JDK 21**, **Maven 3.9+**, and **Node 20.19+ or 22+**.

**API** (dev profile, file-based H2 database, seeds the user `admin` / `admin`):

```bash
cd backend
mvn spring-boot:run
# http://localhost:8080/api/health
# DB console: http://localhost:8080/h2-console  (JDBC URL: jdbc:h2:file:./data/easy-events-dev)
```

**Website** (in a second terminal; `/api` calls are proxied to :8080):

```bash
cd frontend
npm install
npm start
# http://localhost:4200
```

**JavaFX desktop app** (in a third terminal):

```bash
cd desktop
mvn javafx:run
# Different server:  mvn javafx:run -Djavafx.run.jvmArgs="-Dapi.url=https://calendar.example.com"
# Or set the EASY_EVENTS_API environment variable
```

**Tests:** run `cd backend && mvn test`. It covers register, duplicate user, bad login, unauthenticated access, and creating, listing and deleting events.

### Eclipse / Scene Builder

Import the project with *File → Import → Existing Maven Projects* and select the `backend` and `desktop` folders. The FXML files are in `desktop/src/main/resources/application/view/` and still open in Scene Builder. The `fx:id`s and `onAction` handler names are the same as before.

---

## 2. Host it on your own domain

The Docker image serves both the website and the API from one place on port 8080, so the site and the API share an origin and you don't need CORS.

### Option A: your own server (VPS)

This works on any Linux server that runs Docker, such as DigitalOcean, Hetzner, Lightsail, or an Oracle free-tier VM.

1. Buy a domain and add a DNS **A record** (for example `calendar.yourdomain.com`) that points to the server's IP.
2. On the server:
   ```bash
   git clone <your repo> easy-events && cd easy-events
   cp .env.example .env
   nano .env     # set DOMAIN, DB_PASSWORD, and JWT_SECRET (run: openssl rand -base64 48)
   docker compose up -d --build
   ```
3. Open `https://calendar.yourdomain.com`. Caddy gets the HTTPS certificate automatically.

To update the app later: `git pull && docker compose up -d --build`.

### Option B: a hosting platform (Render, Railway, Fly.io)

1. Push the repo to GitHub.
2. Create a **Web Service** from the repo. The platform detects the root `Dockerfile`.
3. Add a managed **PostgreSQL** database. Then set these environment variables:
   - `SPRING_PROFILES_ACTIVE=prod`
   - `DATABASE_URL=jdbc:postgresql://<host>:5432/<db>`. It must use the `jdbc:postgresql://` format, not `postgres://user:pass@...`.
   - `DATABASE_USERNAME`, `DATABASE_PASSWORD`
   - `JWT_SECRET` (at least 32 characters)
   - `PORT` is read automatically if the platform sets it.
4. In the service's settings, add your **custom domain** and create the CNAME record it shows you.

---

## 3. Install it as an app

**Phone or desktop (PWA):** the production site is an installable Progressive Web App.

- **Chrome/Edge:** use the install icon in the address bar.
- **Android:** *Add to Home screen*.
- **iPhone (Safari):** *Share → Add to Home Screen*.

It opens in its own window with the Easy Events icon. The service worker is only enabled in production builds and needs HTTPS (or localhost).

**Native desktop installer (JavaFX):**

```bash
cd desktop
mvn package                     # → target/easy-events-desktop-1.0.0-all.jar
java -jar target/easy-events-desktop-1.0.0-all.jar   # quick test

# Windows .exe/.msi installer. Needs the WiX Toolset; use --type dmg on macOS, --type deb on Linux.
jpackage --name "Easy Events" --input target --main-jar easy-events-desktop-1.0.0-all.jar ^
  --main-class application.Launcher --type exe --win-shortcut --win-menu ^
  --java-options "-Dapi.url=https://calendar.yourdomain.com"
```

`mvn package` bundles the JavaFX native libraries for the OS you build on, so build the installer on each OS you want to support.

---

## Notes and next steps

- `ddl-auto: update` creates the tables automatically. For a long-lived production database, switch to Flyway migrations and `ddl-auto: validate`.
- The desktop app makes its HTTP calls on the UI thread, which is fine for small payloads. If you add slow operations, move them into a `javafx.concurrent.Task`.
- There's no forgot-password flow yet. It was a stub in the original as well. Adding it would mean an email service plus a reset-token endpoint.
- Don't commit `.env`. The JWT secret signs every login token.

---

## License

The code in this repository is released under the [MIT License](LICENSE), **except for the `legacy-javafx/` folder**.

`legacy-javafx/` contains the original UTSA class project, written together with other students. It is included for reference only and is not covered by the MIT License.
