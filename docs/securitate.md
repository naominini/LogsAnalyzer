# LogsAnalyzer – Reguli de securitate

## Metoda de autentificare

Aplicatia utilizeaza autentificare bazata pe JWT (JSON Web Token).

Backend-ul Spring Boot expune un REST API, iar frontend-ul Vue.js comunica cu acesta prin HTTP.

Dupa autentificare, serverul genereaza un token JWT, transmis ulterior in header-ul:
`Authorization: Bearer <token>`

## Roluri

- ADMIN – administratorul aplicatiei, responsabil de gestionarea utilizatorilor si administrarea aplicatiei.
- USER – utilizator obisnuit, care poate incarca, analiza si gestiona propriile fisiere si rezultate.

## Reguli de acces

| Resursa | ANONIM | USER | ADMIN |
|---|---|---|---|
| POST /api/auth/register | da | da | da |
| POST /api/auth/login | da | da | da |
| GET /api/users/me | 401 | da | da |
| PUT /api/users/me | 401 | da | da |
| POST /api/logs/upload | 401 | da | da |
| POST /api/analyses | 401 | da | da |
| GET /api/analyses | 401 | da (proprii) | da |
| GET /api/analyses/{id} | 401 | da (proprie) | da |
| DELETE /api/analyses/{id} | 401 | da (proprie) | da |
| GET /api/admin/users | 401 | 403 | da |
| PUT /api/admin/users/{id} | 401 | 403 | da |
| DELETE /api/admin/users/{id} | 401 | 403 | da |

## Reguli suplimentare

- Parolele utilizatorilor vor fi stocate folosind BCrypt.
- Tokenurile JWT vor avea o perioada limitata de valabilitate.
- Fiecare utilizator poate accesa doar propriile fisiere si analize.
- Operatiile administrative sunt rezervate rolului ADMIN.
- Cheile secrete si parolele nu vor fi publicate in repository-ul GitHub.