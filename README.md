# VeloRent — Sistema de Alquiler de Vehículos

MVP de un sistema para que una empresa de alquiler controle **vehículos, clientes, reservas y
alquileres**. Incluye una API REST para el back-office del empleado y un **formulario público**
(sin login) para que un cliente reserve un vehículo.

Trabajo integrador en equipo (Grupo 3), ficha 3239137 — ADSO. Documentación en español, código en
inglés. El detalle de análisis y diseño está en [`docs/`](docs/) (6 fases, ver
[`docs/00-roadmap.md`](docs/00-roadmap.md)).

## Stack

Java 17 · Spring Boot 3.3 (Web + Data JPA + Validation) · PostgreSQL · Flyway · Maven.

## Requisitos

- JDK 17
- Maven 3.9+
- PostgreSQL 14+ (o Docker, ver más abajo)

## Puesta en marcha (local)

```bash
# 1. Crear la base
psql -h localhost -U postgres -c "CREATE DATABASE alquiler_vehiculos;"

# 2. Configurar credenciales (no se versiona)
cp src/main/resources/application.properties.example src/main/resources/application.properties
#   editar usuario/contraseña si hace falta (o exportar DB_USERNAME / DB_PASSWORD)

# 3. Levantar (Flyway crea el esquema automáticamente al arrancar)
mvn spring-boot:run
```

La app queda en `http://localhost:8080/` (formulario público) y la API en `/api/*`. El esquema
lo crean y versionan las migraciones Flyway de `src/main/resources/db/migration`; Hibernate solo
**valida** que las entidades coincidan (`ddl-auto=validate`), nunca altera la base.

Datos de ejemplo opcionales para demos/pruebas:

```bash
psql -h localhost -U postgres -d alquiler_vehiculos -f docs/04-base-de-datos/sql/02-dml.sql
```

## Puesta en marcha (Docker)

```bash
docker compose up --build
```

Levanta PostgreSQL + la app. En producción, definir `DB_PASSWORD` como variable de entorno.

## Pruebas

```bash
mvn test
```

35 pruebas unitarias de los servicios (reglas de negocio RN12/RN13/RN14, decisiones y CRUD). Corren
sin base de datos y se ejecutan también en CI (GitHub Actions) en cada push y PR. Estrategia y
resultados en [`docs/06-programa-funcional/03-pruebas.md`](docs/06-programa-funcional/03-pruebas.md).

## Endpoints principales

| Módulo | Método y ruta | Descripción |
|---|---|---|
| Vehículos | `GET/POST /api/vehicles`, `GET/PUT /api/vehicles/{id}`, `PATCH /api/vehicles/{id}/deactivate|reactivate` | CRUD + baja/reactivación lógica |
| Clientes | `GET/POST /api/customers`, `GET/PUT /api/customers/{id}`, `PATCH /api/customers/{id}/deactivate|reactivate` | CRUD + baja/reactivación lógica |
| Reservas | `GET/POST /api/reservations`, `GET /api/reservations/{id}`, `PATCH .../confirm|cancel` | Reservas del back-office |
| Alquileres | `GET /api/rentals`, `POST /api/rentals`, `POST /api/rentals/from-reservation/{id}`, `PATCH .../finish|void` | Alquileres (directo o desde reserva) |
| Público | `GET /api/public/available-vehicles`, `POST /api/public/reservations` | Búsqueda y reserva del cliente (sin login, con rate limit) |

Contrato completo (request/response y códigos de error) en
[`docs/06-programa-funcional/02-api.md`](docs/06-programa-funcional/02-api.md).

## Seguridad y decisiones del MVP

Sin autenticación por decisión de alcance (RE03). Aun así, el sistema incorpora: DTOs de
entrada/salida (sin exponer entidades ni PII indebida), validación de entrada, manejo de errores
centralizado, rate limiting del formulario público, cabeceras de seguridad y CORS por orígenes
explícitos, y reglas de negocio garantizadas también a nivel de base (no solapamiento de reservas,
precio/año válidos, bloqueo de borrado físico). Detalle en
[`docs/06-programa-funcional/01-arquitectura.md`](docs/06-programa-funcional/01-arquitectura.md) y
el informe de remediación en [`evaluaciones/remediacion.md`](evaluaciones/remediacion.md).

## Estado

Fases 1–5 (análisis, requerimientos, UML, base de datos, prototipo) cerradas. Fase 6 (programa
funcional) en curso: núcleo de Reservas y Alquileres + formulario público, módulos de Vehículos y
Clientes, y el endurecimiento de seguridad/calidad descrito arriba.
