# LiveScoreApi

The backend behind **[BlitzScore](https://play.google.com/store/apps/details?id=com.blitzscore)**, a live football scores app for Android.

It is a Spring Boot service that sits between the mobile app and an external football data provider. It fetches fixtures, standings, teams and players, shapes them for the app, caches them aggressively, stores users' favourites and sends goal and line-up notifications through Firebase Cloud Messaging.

## Features

- **Live scores and fixtures:** matches by date, grouped by league, with live / finished / upcoming filters.
- **Match details:** events, line-ups, team statistics, player ratings, head-to-head and pre-match predictions.
- **Leagues:** standings, fixtures by round, top scorers, assists and cards.
- **Teams and players:** profiles, squads, season statistics, recent matches, career, trophies, transfers and injuries.
- **Search** across teams, leagues and players.
- **Favourites without accounts:** teams, players and leagues are stored against an anonymous device ID.
- **Push notifications:** goals, line-ups, kick-off reminders and full time, via Firebase Cloud Messaging.
- **Quota-aware mode:** runs safely on a limited data plan (e.g. 100 requests per day). See [API plan modes](#api-plan-modes).
- **WebSocket endpoint** for live updates (STOMP over `/ws-football`, topics under `/topic`).

## Tech stack

| Area | Technology |
|---|---|
| Language / runtime | Java 21 |
| Framework | Spring Boot 3.5 (Web, WebFlux `WebClient`, Data JPA, Cache, WebSocket, Scheduling) |
| Data source | External football data REST API |
| Database | Microsoft SQL Server |
| Caching | Caffeine (in-memory) |
| Notifications | Firebase Admin SDK (Cloud Messaging) |
| Packaging | Docker (multi-stage Maven build) |

## Architecture

```mermaid
flowchart LR
    App[BlitzScore app] -->|REST| API[LiveScoreApi]
    API -->|WebClient + quota guard| AF[Football data API]
    API --> Cache[(Caffeine cache)]
    API --> DB[(SQL Server<br/>favourites, settings, tokens)]
    Sched[Schedulers] --> API
    API -->|FCM| Firebase[Firebase Cloud Messaging] --> App
```

- Every call to the data provider goes through a single `WebClient` bean (`config/ApiConfig.java`). The quota guard (`config/ApiQuotaGuard.java`) is attached to that bean as a filter.
- Background schedulers:
  - one polls live fixtures to detect events and send notifications;
  - one sends kick-off reminders using the fixtures that are already cached, without calling the API.

## Getting started

### Prerequisites

- Java 21
- Maven 3.9+ (or the included `mvnw` wrapper)
- A SQL Server database
- An API key for the football data provider
- A Firebase project with a service account key. This is only needed for push notifications; the API runs without it.

### Configuration

All secrets are read from environment variables; nothing sensitive is committed to the repository. For local development you can put them in a `.env` file in the project root, which is git-ignored and loaded by `spring-dotenv`.

| Variable | Required | Description |
|---|---|---|
| `RAPID_API_KEY` | yes | API key for the football data provider |
| `DB_URL` | yes | JDBC URL, e.g. `jdbc:sqlserver://host:1433;databaseName=livescore;encrypt=true;trustServerCertificate=true` |
| `DB_USERNAME` | yes | Database user |
| `DB_PASSWORD` | yes | Database password |
| `API_PAID` | no | `true` for a paid data plan, `false` (default) for a limited free plan. See below. |
| `FIREBASE_CREDENTIALS` | no | The full JSON content of the Firebase service account key |
| `FIREBASE_CREDENTIALS_FILE` | no | Or a path to that JSON file |
| `ADMIN_TOKEN` | no | Secret for the admin endpoints (see [Admin endpoints](#admin-endpoints)). If unset, they are disabled. |

The service looks for Firebase credentials in this order:
1. `FIREBASE_CREDENTIALS`
2. `FIREBASE_CREDENTIALS_FILE`
3. `/etc/secrets/firebase-service-account.json` (Render secret file)
4. `src/main/resources/firebase-service-account.json` (local development only, git-ignored)

If none is found, the API still starts and notifications are simply disabled.

### Run locally

```bash
./mvnw spring-boot:run
```

The API listens on `http://localhost:8080`.

### Run with Docker

```bash
docker build -t livescore-api .
docker run -p 8080:8080 --env-file .env livescore-api
```

## API plan modes

The free data plan allows **100 requests per day**. The `API_PAID` variable switches how the service uses its quota.

| | `API_PAID=true` | `API_PAID=false` (default) |
|---|---|---|
| Requests to the data provider | Unlimited, as needed | Capped per day (stops at 97 by default) |
| Response reuse | Normal Caffeine caches | Every response is stored and reused for a long time |
| Live polling for notifications | Every 20 seconds | Off (or every `FREE_LIVE_POLL_MINUTES`) |
| When the quota runs out | — | Serves the last stored response, or an empty result; never crashes |

How long responses are reused in free mode:

| Data | Reused for |
|---|---|
| Today's fixtures | 2 h |
| Yesterday's and tomorrow's fixtures | 4 h |
| Match details | 30 min |
| Standings | 6 h |
| Top scorers | 12 h |
| Team and player profiles | 7 days |

The daily counter is synced with the provider's rate-limit response headers, so it stays correct across restarts. The quota resets at 00:00 UTC.

Optional tuning for free mode:

| Variable | Default | Description |
|---|---|---|
| `API_DAILY_LIMIT` | `100` | Daily request allowance |
| `API_SAFETY_MARGIN` | `3` | Requests kept in reserve |
| `FREE_LIVE_POLL_MINUTES` | `0` | Live polling interval in minutes (`0` = off) |
| `API_BACKGROUND_RESERVE` | `40` | Live polling stops when fewer requests than this remain |
| `FREE_CACHE_MB` | `24` | Memory limit for stored responses |

You can check the current usage at **`GET /api-usage`**.

## API overview

All endpoints are `GET` unless noted. Most take query parameters such as `date`, `timezone`, `id`, `league`, `season`, `fixtureId` and `teamId`.

| Group | Endpoints |
|---|---|
| Fixtures | `/fixtures/full` (a day's matches grouped by league), `/fixtures/fullStatus`, `/fixtures/` (single match), `/fixtures/events`, `/fixtures/lineups`, `/fixtures/statistic`, `/fixtures/players`, `/fixtures/playerStats`, `/fixtures/h2h`, `/fixtures/prediction`, `/fixtures/league`, `/fixtures/team`, `/fixtures/last`, `/fixtures/next` |
| Leagues | `/league`, `/league/standing`, `/league/topPlayers`, `/league/scorers`, `/league/active/team`, `/special/cup/fixtures`, `/special/cup/standing` |
| Teams | `/teams`, `/teams/squad`, `/teams/statistics`, `/teams/players`, `/teams/missing` |
| Players | `/player`, `/player/statistics`, `/player/seasons`, `/player/teams`, `/player/trophies`, `/player/transfers`, `/player/sidelined`, `/player/recent`, `/player/coach` |
| Search | `/search/teams`, `/search/leagues`, `/search/players`, `/search/matches` |
| Favourites | `/favorites/user`, `/favorites/all`, `POST/DELETE /favorites/teams`, `POST/DELETE /favorites/players`, `POST/DELETE /favorites/leagues`, `GET/PUT /favorites/settings` |
| Status | `/api-usage` |

## Admin endpoints

A few endpoints are for maintenance only and are not used by the app:
- `GET /favorites/all`
- `GET /favorites/tokens/team`, `GET /favorites/tokens/player`
- `POST /favorites/seed/players`
- `POST /league/persistance/add`

They are blocked unless the request carries the `X-Admin-Token` header with the value of the `ADMIN_TOKEN` environment variable. When `ADMIN_TOKEN` is not set, they are always blocked.

```bash
curl -X POST -H "X-Admin-Token: $ADMIN_TOKEN" https://your-service.onrender.com/favorites/seed/players
```

## Deployment

The service runs on [Render](https://render.com) as a Docker web service:

1. Create a **Web Service** from this repository. Render detects the `Dockerfile`.
2. Add the environment variables listed above.
3. Add the Firebase key as a **Secret File** named `firebase-service-account.json`.

Render's free instance has 512 MB of RAM and sleeps after 15 minutes of inactivity. Waking up clears the in-memory caches, so in free API mode the service spends quota again to refill them. Pinging `/api-usage` every 10 minutes (for example with cron-job.org) keeps it awake and costs no API quota.

## Data source

Football data comes from an external provider. You need your own API key to run this project.

## License

The source code is released under the [MIT License](LICENSE).

The **BlitzScore** name and logo are not covered by this license and may not be used for other apps or services.
