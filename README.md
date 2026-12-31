# LogsAnalyzer

Aplicație web pentru încărcarea, procesarea și analizarea fișierelor de log.

## Tehnologii
- Java 21
- Spring Boot
- PostgreSQL
- Vue 3
- Docker
- JWT Authentication
- Flyway
- Chart.js
- Playwright

## Funcționalități
- Înregistrare și autentificare utilizatori.
- Roluri ADMIN și USER.
- Administrarea utilizatorilor.
- Încărcarea fișierelor `.log` și `.txt`.
- Parsarea logurilor Spring și Apache.
- Căutare, filtrare și sortare.
- Statistici și grafice.
- Progresul încărcării în timp real (SSE).
- Ștergerea fișierelor.
- Teste unitare, de integrare și E2E.

## Conturi de test

| Rol | Email | Parolă |
|---|---|---|
| ADMIN | admin@example.com | test123 |
| USER | user@example.com | test123 |

## Pornire

Este necesar Docker Desktop.

Din folderul proiectului, rulează:

```bash
docker compose up --build -d
```

Aplicația frontend:
http://localhost:5173

Backend API:
http://localhost:8080

Swagger UI:
http://localhost:8080/swagger-ui.html

## Oprire

```bash
docker compose down
```

## Teste

Backend (dacă Maven este configurat):

```bash
mvn test
```

Alternativ, pe Windows, folosind Maven Wrapper:

```powershell
.\mvnw.cmd test
```

Frontend E2E (din folderul `frontend`):

```bash
npx playwright test
```
