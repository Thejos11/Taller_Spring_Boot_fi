# TaskFlow API

API RESTful para la gestión de tareas y categorías, construida con Spring Boot 4, Spring Data JPA, MySQL, Spring Security, JWT, Bean Validation y Springdoc OpenAPI.

## Requisitos

- Java 17 o superior.
- MySQL 8 o superior en `localhost:3306`.
- Maven Wrapper incluido (`mvnw` / `mvnw.cmd`).

## Configuración rápida

La aplicación usa variables de entorno con valores por defecto para desarrollo:

| Variable | Valor por defecto |
|---|---|
| `SERVER_PORT` | `8080` |
| `TASKFLOW_DB_URL` | `jdbc:mysql://localhost:3306/taskflow?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `TASKFLOW_DB_USERNAME` | `root` |
| `TASKFLOW_DB_PASSWORD` | `1234` |
| `TASKFLOW_JWT_SECRET` | Clave Base64 de desarrollo |
| `TASKFLOW_JWT_EXPIRATION_MS` | `28800000` (8 horas) |
| `TASKFLOW_BOOTSTRAP_USERNAME` | `admin` |
| `TASKFLOW_BOOTSTRAP_PASSWORD` | `admin123` |
| `TASKFLOW_CORS_ALLOWED_ORIGINS` | `http://localhost:3000,http://localhost:5173` |
| `TASKFLOW_CORS_MAX_AGE` | `3600` |

> Para seguir las guías que usan el puerto `8081`, ejecuta con `SERVER_PORT=8081`.

## Ejecutar

```bash
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Health check público: `http://localhost:8080/api/v1/health`

## Autenticación

1. Inicia sesión:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

2. Usa el token en las rutas protegidas:

```bash
curl http://localhost:8080/api/v1/tasks \
  -H "Authorization: Bearer <token>"
```

El registro público (`POST /api/v1/auth/register`) siempre asigna el rol `USER`.

## Endpoints principales

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/health` | Estado del servicio (público) |
| `POST` | `/api/v1/auth/register` | Registro de usuario |
| `POST` | `/api/v1/auth/login` | Inicio de sesión y emisión de JWT |
| `GET` | `/api/v1/tasks?completed=&search=` | Listar y filtrar tareas |
| `GET` | `/api/v1/tasks/{id}` | Obtener una tarea |
| `POST` | `/api/v1/tasks` | Crear una tarea |
| `PUT` | `/api/v1/tasks/{id}` | Actualizar una tarea |
| `PATCH` | `/api/v1/tasks/{id}/complete` | Marcar como completada |
| `DELETE` | `/api/v1/tasks/{id}` | Eliminar una tarea |
| `GET` | `/api/v1/categories` | Listar categorías |
| `POST` | `/api/v1/categories` | Crear una categoría |
| `DELETE` | `/api/v1/categories/{id}` | Eliminar una categoría |
| `GET` | `/api/v1/stats` | Métricas agregadas de tareas |

## Pruebas

```bash
./mvnw test
```

La suite usa un perfil `test` con H2 en memoria, por lo que no necesita MySQL.

## Decisiones de seguridad y CORS

- JWT sin estado, con expiración configurable y filtro `OncePerRequestFilter`.
- Contraseñas cifradas con BCrypt.
- CORS con orígenes explícitos, sin comodines, y caché de preflight (`max-age`).
- Respuestas de error homogéneas para `400`, `401`, `403`, `404`, `409`, `415`, `500`.
- El registro público no permite crear administradores.
