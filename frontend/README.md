# NEBULA frontend

The React and Vite client for NEBULA, a semantic movie discovery app. The full project setup, backend API contracts, and vector-index workflow are documented in the [project README](../README.md).

## Start the frontend

From this directory:

```powershell
npm ci
npm run dev -- --port 5174
```

Open [http://localhost:5174](http://localhost:5174). Vite proxies `/api` requests to Spring Boot at `http://localhost:8080` by default. If the backend uses another address, set `VITE_BACKEND_PROXY_TARGET` in `.env.local` and restart Vite.

For a production deployment, set `VITE_API_BASE_URL` to the API origin or a same-origin reverse proxy.
