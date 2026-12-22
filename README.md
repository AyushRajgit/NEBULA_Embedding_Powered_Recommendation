# NEBULA — Semantic Movie Discovery

NEBULA is a movie discovery app that searches by meaning. Describe the kind of story or mood you want and the backend returns the nearest movie vectors from Upstash, ranked by cosine similarity.

## What’s included

- Natural-language movie search with live similarity scores
- Movie catalog loaded from the MySQL database
- Manual vector-index setup from the Settings page
- Similar-movie suggestions on movie details
- Mood discovery, watchlist, and search history
- JWT-protected NEBULA accounts with email/password sign-in
- Interactive Vector Universe illustration; its plotted coordinates are demo data, not the backend’s raw embeddings

## App screenshots

### Home

![NEBULA home page with semantic search and movie recommendations](docs/screenshots/home.png)

### Semantic search

![NEBULA natural-language search workflow and live movie recommendations](docs/screenshots/semantic-search.png)

### Vector Universe

![NEBULA interactive Vector Universe view](docs/screenshots/vector-universe.png)

### Mood discovery

![NEBULA mood discovery page](docs/screenshots/mood-discovery.png)

## Architecture

```text
Browser (Vite :5174) → Vite /api proxy → Spring Boot (:8080)
                                      ├─ MySQL movie catalog
                                      ├─ Jina embeddings
                                      └─ Upstash Vector search
```

The frontend sends API requests to relative `/api/...` paths. In development, Vite forwards them to Spring Boot. The frontend port (`5174`) and API port (`8080`) are separate.

## Requirements

- Java 21
- Node.js and npm
- MySQL with a database configured for the backend
- Jina API credentials and an Upstash Vector REST endpoint/token
- TMDB access token if you want to import popular movies through the backend

## Configure the backend

Spring Boot reads these values from the process environment. A plain `.env` file is not loaded automatically by Spring Boot, so add the values to your IntelliJ Run Configuration or export them in the shell before starting the backend. Keep the values private and out of Git.

Required environment variable names:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
TMDB_ACCESS_TOKEN
K_RECOMMENDATION
JINA_API_KEY
JINA_URL
UPSTASH_VECTOR_REST_URL
UPSTASH_VECTOR_REST_TOKEN
JWT_SECRET
FRONTEND_ORIGINS
ADMIN_EMAILS
```

`JWT_SECRET` must be a private value with at least 32 bytes. Set it through the process environment and keep it out of Git. `FRONTEND_ORIGINS` can be a comma-separated list of allowed browser origins and defaults to the local Vite ports.

Set `ADMIN_EMAILS` to a comma-separated list of trusted account emails before registering or signing in those accounts. Their JWTs receive `ROLE_ADMIN`; other accounts receive `ROLE_USER`. Method-level `@PreAuthorize` checks are enabled.

The Jina model and embedding dimensions are configured in `Recommendation_System/src/main/resources/application.properties`. The vector service expects 768-dimensional embeddings. The backend uses port `8080` by default.

## Run locally

Start Spring Boot from the project root in one terminal after configuring its environment variables:

```powershell
cd Recommendation_System
.\mvnw.cmd spring-boot:run
```

Start the frontend in a second terminal:

```powershell
cd frontend
npm ci
npm run dev -- --port 5174
```

Open [http://localhost:5174](http://localhost:5174). Vite’s `/api` proxy targets `http://localhost:8080` by default.

If Spring Boot uses another port, create `frontend/.env.local` with the matching target and restart Vite:

```dotenv
VITE_BACKEND_PROXY_TARGET=http://localhost:8080
```

For a production build that calls an API directly, set `VITE_API_BASE_URL` to the API origin or a same-origin reverse proxy. Leave it unset during local development to use Vite’s `/api` proxy.

## Deploy the backend to Render with Docker

Create a Render **Web Service** from the repository, choose **Docker**, and use the repository root as the build context. The root `Dockerfile` builds only `Recommendation_System`; the frontend is excluded from the Docker context. Render supplies `PORT`, which Spring Boot reads at startup (local default: `8080`). Add the backend environment variables listed above in Render, including a stable `JWT_SECRET`, `ADMIN_EMAILS`, and the exact production `FRONTEND_ORIGINS`. The configured MySQL database must be reachable from Render.

## First-time movie and vector setup

1. Start MySQL and Spring Boot. Confirm the backend is listening on port `8080`.
2. Set `ADMIN_EMAILS` to your trusted admin email, restart Spring Boot, then sign in with that account. In **Settings → Admin data tools**, choose a TMDB page and click **Import page**. The admin endpoint fetches and upserts those movies into MySQL.
3. In the same admin tools section, click **Build vector index**. The backend embeds the current database movies and upserts their vectors and metadata to Upstash. This can take about five minutes. Run it again after importing or changing movies.
4. Search from the home page or Semantic Search page. Each search embeds the query and asks Upstash for its nearest movie vectors.

The vector-index build is a manual action. Semantic search does not rebuild every movie vector for each query. The frontend allows up to six minutes for these backend requests.

## API contracts used by the frontend

| Method and path | Request | Response |
| --- | --- | --- |
| `GET /api/fetchMovies/all` | No body | Array of `{ id, original_title, overview, popularity, poster_path }` |
| `POST /api/naturalLanguage/similarMovie` | `{ "naturalLanguage": "..." }` | Array of `{ movieId, movieName, description, cosineSimilarity, imageUrl }` |
| `POST /api/currentMovie/similarity` | `{ movieId, movieName, description, cosineSimilarity, imageUrl }` | Same recommendation array |
| `POST /api/movies/embedding/createVector` | No body | `{ status, message }` |
| `POST /api/auth/register` | `{ "fullName": "...", "email": "...", "password": "..." }` | Account summary and JWT access token |
| `POST /api/auth/login` | `{ "email": "...", "password": "...", "rememberMe": false }` | Account summary and JWT access token |
| `GET /api/auth/me` | Bearer access token | Signed-in account summary |
| `GET /api/database/addMovie/{page}` | Admin bearer access token | TMDB movies fetched and saved to MySQL |

Registration stores a BCrypt password hash. The short session token lasts 12 hours; choosing “Remember me” issues a 7-day token. All non-auth API routes require `Authorization: Bearer <accessToken>`. Google sign-in is enabled when the same Google Web client ID is configured as `VITE_GOOGLE_CLIENT_ID` in the frontend build environment and `GOOGLE_CLIENT_ID` in the backend environment. The frontend sends Google's ID token to the backend, which verifies it and issues a NEBULA JWT. The OAuth client secret is not used by this flow and must not be added to the frontend. Password recovery and email verification still need provider/backend configuration.

Natural-language and current-movie similarity routes are **POST** routes. The catalog route is **GET**. The similarity value is a cosine similarity score, not a probability. Poster URLs may be full URLs or TMDB-relative paths.

## Troubleshooting

- **The page shows demo results:** confirm Spring Boot is running and that Vite points to its port. Check the Spring console for errors from Jina or Upstash.
- **“Request method GET is not supported”:** the semantic route requires POST with the JSON body shown above. Restart an old frontend dev server if it still sends GET.
- **Vector-index build returns HTTP 500:** inspect the full Spring stack trace because the response body may omit the underlying exception. Check the database connection, Jina and Upstash configuration, and the backend logs for the failing record or provider call.
- **Search takes a long time:** first-time vector creation can take about five minutes. Keep the Settings page open until it reports success, then run the search.
- **Port mismatch:** the frontend is on `5174`; the Spring API is normally on `8080`. Changing the Vite port does not change the API proxy target.

## Project layout

```text
.
├── README.md
├── docs/
│   └── screenshots/              README preview images
├── frontend/                     React and Vite application
│   ├── .env.example
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── App.jsx
│       ├── main.jsx
│       ├── components/
│       │   ├── common/
│       │   ├── graph/
│       │   ├── layout/
│       │   ├── movies/
│       │   ├── search/
│       │   └── vector/
│       ├── context/
│       ├── data/
│       ├── hooks/
│       ├── pages/
│       └── services/
└── Recommendation_System/        Spring Boot Maven module
    ├── .mvn/
    ├── mvnw
    ├── mvnw.cmd
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/backend/Recommendation_System/
        │   │   ├── config/
        │   │   ├── controller/
        │   │   ├── dto/
        │   │   ├── dto_mapper/
        │   │   ├── embedding_modal/
        │   │   ├── entity/
        │   │   ├── enums/
        │   │   ├── exceptions/
        │   │   ├── repository/
        │   │   └── service/
        │   └── resources/
        │       └── application.properties
        └── test/java/com/backend/Recommendation_System/
            └── RecommendationSystemApplicationTests.java
```
