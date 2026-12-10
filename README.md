# 玄火

This repository contains the Vue OA frontend and the Spring Boot / Activiti backend:

- `oa-vue-master/` — Vue 2 frontend.
- `yabo-activiti-master/` — Java backend.

The backend integrates with external services. Credentials are not stored in source and must be supplied through deployment environment configuration. The source expects these environment variables for the corresponding integrations:

- `CDNETWORK_ACCESS_KEY` and `CDNETWORK_SECRET_KEY` (mapped to Spring properties `cdnetwork.access-key` and `cdnetwork.secret-key`).
- `ADMIN301_API_KEY`.
- `MANGO_AUTHORIZATION`, `MANGO_ORGANIZATION_TOKEN`, `MANGO_ROBOT_TOKEN`, and `MANGO_UAT_ROBOT_KEY`.
- `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `SPRING_REDIS_USERNAME`, and `SPRING_REDIS_PASSWORD` when running the backend with the `local` profile.
- `NPM_AUTH` (base64 `username:password` or the registry token) when installing frontend packages from the configured private npm registry.

For local development, start the backend with the `test,local` profiles and the frontend with `npm run serve`. The frontend development server proxies API requests to `http://localhost:8080`.

The frontend can use a local demo identity when the SSO service is unavailable. Set `VUE_APP_LOCAL_DEMO_AUTH=true` in `oa-vue-master/.env.local`, then restart `npm run serve`. This bypass is limited to Vue's development build and is disabled in test and production builds. The demo identity displays the application shell and menus only; protected backend data and actions still require a real SSO token.
