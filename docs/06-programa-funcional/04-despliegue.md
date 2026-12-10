# Fase 6 — Despliegue y operación

> Documento pedido por la auditoría (hallazgos SPA-03, SEC-08, DOC-03).

## 1. Configuración por entorno

La configuración de ejecución vive en `application.properties` (local, **no versionado**; plantilla
en `application.properties.example`) y en el perfil `docker` (`application-docker.properties`,
versionado y **sin secretos**). Las credenciales se leen de variables de entorno:

| Variable | Uso | Defecto (sólo dev) |
|---|---|---|
| `DB_URL` | URL JDBC de PostgreSQL | `jdbc:postgresql://localhost:5432/alquiler_vehiculos` |
| `DB_USERNAME` | usuario | `postgres` |
| `DB_PASSWORD` | contraseña | `postgres` |
| `CORS_ORIGINS` | orígenes permitidos (coma-separados) | `http://localhost:8080` |
| `PUBLIC_RATE_LIMIT` | peticiones/min por IP en el formulario público | `10` |

En producción es **obligatorio** definir `DB_USERNAME`/`DB_PASSWORD` y no dejar los valores de
ejemplo (hallazgo SEC-05).

## 2. Esquema de base de datos

Lo gestiona **Flyway** al arrancar: aplica las migraciones de `src/main/resources/db/migration` en
orden y registra el estado en la tabla `flyway_schema_history`. Hibernate corre en `validate`, así
que si el código y el esquema divergen, la app no levanta (falla rápido y visible). Para agregar un
cambio de esquema se crea una nueva migración `V3__...sql`; nunca se edita una ya aplicada.

## 3. Ejecutar

### Local

```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
mvn spring-boot:run
```

### Docker (reproducible)

```bash
docker compose up --build        # PostgreSQL + app
# con contraseña propia:
DB_PASSWORD=unaClaveFuerte docker compose up --build
```

El `Dockerfile` es multi-stage (compila con Maven, corre sobre JRE 17). El `.dockerignore` evita
que el `application.properties` local entre a la imagen.

## 4. Límites de recursos (resistencia a ráfagas)

Configurados en las properties (hallazgos SEC-06/SEC-08, pruebas D-10/D-11):
`server.tomcat.threads.max`, `server.tomcat.accept-count`, `spring.datasource.hikari.maximum-pool-size`
y timeouts. Para un despliegue real se recomienda además un *rate limit* en el borde
(Nginx/API gateway) y HTTPS terminado en el proxy.

## 5. Checklist previo a desplegar

- [ ] `DB_USERNAME`/`DB_PASSWORD` definidos por entorno (no los de ejemplo).
- [ ] `mvn test` en verde y CI en verde.
- [ ] Migraciones Flyway revisadas (sin editar versiones ya aplicadas).
- [ ] `CORS_ORIGINS` con el dominio real del front.
- [ ] Respaldo (`pg_dump`) de la base antes de migrar en un entorno con datos.
