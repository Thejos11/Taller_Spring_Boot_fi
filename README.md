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
| `PORT` | No definido (Render lo inyecta automáticamente) |
| `SERVER_PORT` | `8080` (se usa si `PORT` no existe) |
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

## Despliegue en Render con Docker

El repositorio incluye un `Dockerfile` multi-etapa (Maven + JRE 17) y un
`.dockerignore`. Render construye la imagen y ejecuta el contenedor.

### 1. Crear el Web Service

1. En Render: **New +** -> **Web Service**.
2. Conecta GitHub y selecciona este repositorio.
3. **Runtime**: `Docker`.
4. **Instance Type**: `Free`.
5. **Health Check Path**: `/api/v1/health`.
6. Agrega las variables de entorno (sección siguiente) y crea el servicio.

### 2. Variables de entorno

| Variable | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `TASKFLOW_DB_URL` | `jdbc:mysql://<host>:<puerto>/defaultdb?sslMode=REQUIRED&serverTimezone=UTC&characterEncoding=UTF-8` |
| `TASKFLOW_DB_USERNAME` | usuario de Aiven (p. ej. `avnadmin`) |
| `TASKFLOW_DB_PASSWORD` | contraseña de Aiven (nunca se sube al repositorio) |
| `TASKFLOW_JWT_SECRET` | clave Base64 de al menos 256 bits, distinta a la de desarrollo |
| `TASKFLOW_BOOTSTRAP_USERNAME` | usuario administrador inicial |
| `TASKFLOW_BOOTSTRAP_PASSWORD` | contraseña segura (no `admin123`) |
| `TASKFLOW_CORS_ALLOWED_ORIGINS` | orígenes exactos del frontend, separados por coma (admite comodines como `https://*.onrender.com`) |

> Nota: Aiven entrega el URI con `ssl-mode=REQUIRED`, pero el driver JDBC de
> MySQL espera `sslMode=REQUIRED`.

### 3. Probar el contenedor en local (opcional)

```bash
docker build -t taskflow-api .
docker run --rm -p 8080:8080 --env-file .env taskflow-api
```

El archivo `.env` está ignorado por Git; úsalo solo para pruebas locales.

### 4. Verificar el despliegue

- `https://<servicio>.onrender.com/api/v1/health`
- `https://<servicio>.onrender.com/swagger-ui.html`
- Login: `POST /api/v1/auth/login` y luego **Authorize** con `Bearer <token>`.

> El plan gratuito de Render suspende la instancia tras 15 minutos de
> inactividad; la primera petición puede tardar entre 30 y 60 segundos
> (_cold start_).
