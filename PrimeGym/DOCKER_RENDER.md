# PrimeGym — Despliegue con Docker en Render

Guía técnica para construir la imagen Docker de **PrimeGym** (Java 21, Spring Boot 3.5, Spring MVC, Thymeleaf, Spring Data JPA y Supabase PostgreSQL) y desplegarla en **Render** como *Web Service*.

---

## 1. Archivos creados y ajustados

- **`Dockerfile`**: construcción multietapa (*multi-stage build*):
  - Etapa `build` (`maven:3.9-eclipse-temurin-21`): descarga dependencias y compila el JAR ejecutable (`primegym-1.0.0-SNAPSHOT.jar`) incluyendo las vistas Thymeleaf y los recursos estáticos (`/css`, `/js`, `/img`).
  - Etapa final (`eclipse-temurin:21-jre`): imagen liviana de ejecución sin Maven, sin código fuente y sin archivos de credenciales, con límite de memoria `JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65.0"`.
- **`.dockerignore`**: excluye `target/`, `.git`, metadatos de Eclipse (`.settings/`, `.project`, `.classpath`), `.env*`, `primegym-local.properties` y `*.log` del contexto de compilación.
- **`src/main/resources/application.properties`**: configurado con `server.port=${PORT:8102}` y `server.address=0.0.0.0` (en Eclipse/local usa `8102`; en Render usa el puerto asignado por la variable `PORT`).
- **`.gitignore`**: verificado para evitar subir `primegym-local.properties`, `.env`, `.env.*`, `/target/` y `*.log`.

---

## 2. Construir la imagen Docker

Desde la carpeta `PrimeGym` (donde está `pom.xml` y `Dockerfile`):

```bash
docker build -t primegym .
```

---

## 3. Ejecutar PrimeGym localmente con Docker

Pasa las variables de entorno de Supabase sin escribir contraseñas en el Dockerfile ni en el repositorio (puedes usar `--env-file` apuntando a un archivo local ignorado por Git):

```bash
docker run --rm -p 8102:8102 \
  -e PORT=8102 \
  -e SUPABASE_DB_URL="jdbc:postgresql://aws-0-us-east-2.pooler.supabase.com:5432/postgres?sslmode=require" \
  -e SUPABASE_DB_USER="postgres.TU_PROJECT_REF" \
  -e SUPABASE_DB_PASSWORD="TU_CONTRASENA_DE_BD" \
  primegym
```

Luego abre en tu navegador:
- Landing page: `http://localhost:8102/`
- Inicio de sesión: `http://localhost:8102/login`

---

## 4. Variables de entorno necesarias

| Variable | Obligatoria | Descripción |
| --- | --- | --- |
| `SUPABASE_DB_URL` | Sí | URL JDBC de Supabase (**Session pooler** recomendado con `?sslmode=require`). |
| `SUPABASE_DB_USER` | Sí | Usuario PostgreSQL del pooler (ej. `postgres.<project_ref>`). |
| `SUPABASE_DB_PASSWORD` | Sí | Contraseña de la base de datos PostgreSQL (no usar API keys `sb_publishable` / `sb_secret`). |
| `PORT` | Automática en Render | Puerto HTTP asignado por Render. Si no se define, usa `8102`. |
| `PRIMEGYM_ADMIN_USERNAME` | Opcional | Solo si necesitas crear un administrador inicial en el primer arranque. |
| `PRIMEGYM_ADMIN_PASSWORD` | Opcional | Contraseña del administrador inicial (eliminar tras el primer inicio). |
| `PRIMEGYM_DEMO_ENABLED` | No (`false` por defecto) | Mantener en `false` en producción/Render público. |

---

## 5. Configuración en Render (Web Service con Docker)

1. Crea un nuevo **Web Service** en Render conectado a tu repositorio.
2. En **Root Directory**, indica `PrimeGym` (la carpeta que contiene `pom.xml` y `Dockerfile`), si el repositorio tiene esa subcarpeta en la raíz.
3. En **Runtime**, selecciona **Docker** (Render detectará automáticamente `Dockerfile`).
4. En **Environment Variables**, configura `SUPABASE_DB_URL`, `SUPABASE_DB_USER` y `SUPABASE_DB_PASSWORD` (y opcionalmente `PRIMEGYM_DEMO_ENABLED=false`).
5. No fijes `PORT` manualmente: Render inyecta `PORT` automáticamente y Spring Boot escuchará en `0.0.0.0:${PORT}`.
6. Antes del primer despliegue, asegúrate de haber ejecutado los scripts SQL en **Supabase → SQL Editor** en orden:
   - `supabase/01_esquema.sql`
   - `supabase/03_mejoras_multimedia_catalogo.sql`
   - `supabase/04_modulo_evolucion.sql`

---

## 6. Problemas frecuentes y soluciones

- **`Schema-validation: missing table [...]`**: `spring.jpa.hibernate.ddl-auto=validate` exige que el esquema `primegym` y todas sus tablas existan en Supabase. Ejecuta los scripts SQL incrementales en Supabase antes de arrancar.
- **`Network is unreachable` / error IPv6**: usa el host de **Session pooler** (`...pooler.supabase.com:5432`) en `SUPABASE_DB_URL` en lugar de `db.<ref>.supabase.co`.
- **`FATAL: password authentication failed`**: verifica que `SUPABASE_DB_PASSWORD` sea la contraseña de la base de datos (*Project Settings → Database*) y no una API key.
- **Error de puerto / timeout en Render**: confirma que `server.port=${PORT:8102}` y `server.address=0.0.0.0` estén presentes en `application.properties`.
- **Consumo alto de memoria en plan gratuito de Render (512 MB)**: el Dockerfile ya define `JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65.0"` para evitar reinicios por *Out Of Memory (OOM)*.

---

## 7. Cómo comprobar que JPA se conecta a Supabase

En los logs de Render (o de `docker run`), verifica estas líneas al arrancar:
1. `HikariPool-1 - Start completed.` (conexión JDBC TLS establecida con Supabase).
2. `Initialized JPA EntityManagerFactory for persistence unit 'default'` (Hibernate validó el esquema `primegym` correctamente).
3. `Started PrimeGymApplication in ... seconds` (Tomcat activo en el puerto asignado).
4. Abre la URL pública `/` y `/login`: la landing cargará los planes activos desde `PlanRepository` (Supabase) y el inicio de sesión validará usuarios contra `primegym.usuarios`.
