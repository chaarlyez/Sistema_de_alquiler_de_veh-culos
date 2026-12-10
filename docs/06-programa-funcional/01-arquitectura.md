# Fase 6 — Arquitectura del programa funcional

> Documento de arquitectura pedido por la auditoría (hallazgos SPA-03, ARC-04, DOC-03).

## 1. Vista general

Arquitectura en capas clásica de Spring Boot, sin sub-paquetes innecesarios (nivel junior):

```
Empleado (Postman/curl/front) ─► API REST  /api/vehicles, /api/customers,
                                            /api/reservations, /api/rentals
Cliente (navegador)           ─► Formulario público  /  +  /api/public/*
                                        │
                                        ▼
                     Controller ─► Service ─► Repository ─► Model (JPA)
                                        │
                                        ▼
                                  PostgreSQL (Flyway)
```

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Controller | `controller` | Reciben HTTP, validan el body (`@Valid`), mapean DTO↔entidad, delegan al service. No tienen lógica de negocio. |
| DTO | `dto` | Objetos de entrada/salida y el mapper. Aíslan la API de las entidades. |
| Service | `service` | Reglas de negocio y transacciones. |
| Repository | `repository` | Acceso a datos con Spring Data JPA (consultas derivadas y `@Query` parametrizadas). |
| Model | `model` | Entidades JPA. |
| Config | `config` | Filtros transversales (rate limit, cabeceras) y CORS. |

## 2. Capa de DTOs (por qué dejó de exponerse la entidad)

En el MVP original las entidades JPA se serializaban directo. Se cambió por **DTOs** por dos motivos
que la auditoría marcó como graves:

- **Mass assignment (SEC-02, prueba D-02):** sin DTO el cliente podía mandar `id`, `status`,
  `totalAmount`, `active` y el objeto los aceptaba. Los *request DTOs* (`VehicleRequest`,
  `ReservationRequest`, …) sólo exponen los campos que el cliente puede fijar; el resto lo decide el
  servidor.
- **Exposición de PII (SEC-02, prueba D-03):** los *response DTOs* controlan qué sale. El formulario
  público recibe `PublicReservationResponse` (neutro: sin datos de otros clientes y sin revelar si
  el documento ya existía); el back-office sí recibe `CustomerResponse` con los datos que el empleado
  necesita.

El mapeo vive en `ApiMapper` (métodos estáticos), así ningún endpoint serializa una entidad por
descuido.

## 3. Manejo de errores

Un único `@RestControllerAdvice` (`GlobalExceptionHandler`) traduce las excepciones a un JSON
estable (`ApiError`: timestamp, status, error, message, path, fields). Nunca se filtra SQL ni stack
trace al cliente; los 500 se registran en el log del servidor. Códigos usados: 400 (validación),
404 (no encontrado), 405 (método), 409 (conflicto de negocio o de datos), 500 (inesperado).

## 4. Persistencia y migraciones

- **Flyway** versiona el esquema (`db/migration/V1__baseline_schema.sql`,
  `V2__hardening_constraints.sql`). Reemplaza a `ddl-auto=update`, que no era reproducible (DBA-02,
  SEC-04). Hibernate corre en `validate`: si una entidad y la tabla no coinciden, la app no arranca.
- **Reglas garantizadas por la base**, no sólo por el servicio:
  - No solapamiento de reservas (RN12): constraint `EXCLUDE USING gist` — dos requests concurrentes
    no pueden crear ambas la misma reserva (DBA-01, API-05, pruebas D-05/D-15).
  - Precio > 0 y año 1950–2100 (DBA-05, D-14).
  - Borrado físico bloqueado por trigger (RN15, DBA-06, D-16); la baja es siempre lógica.
  - Columnas `created_at`/`updated_at` para trazabilidad (DBA-04).

## 5. Seguridad (dentro del alcance "sin login")

No hay autenticación por decisión de alcance (RE03). Lo que sí se implementó:

- **Rate limiting** por IP del formulario público (`RateLimitFilter`), contra spam de reservas
  (SEC-03, D-01).
- **Cabeceras de seguridad** (`SecurityHeadersFilter`): `X-Content-Type-Options`, `X-Frame-Options`,
  `Referrer-Policy`, `Content-Security-Policy` (SEC-06, D-12).
- **CORS** restringido a orígenes explícitos por configuración (`WebConfig`), nunca `*` con
  credenciales.
- Se usaron **filtros simples** en vez de Spring Security para mantener el MVP liviano y legible.
  Deuda futura explícita: adoptar Spring Security (auth, roles, CSRF) y un CAPTCHA en el formulario
  público antes de un uso real.

## 6. Decisiones de negocio resueltas (4–12)

Están implementadas en los servicios (`ReservationService`, `RentalService`) y documentadas en
`docs/05-mockups/04-revision-integracion.md` sección 4: vehículo en mantenimiento no reservable
(6), reserva no puede iniciar en el pasado (9), documento sólo dígitos (11), alta pública
transaccional del cliente (12), cálculo de días con redondeo hacia arriba y mínimo un día (7/RN13),
aviso de reserva próxima de otro cliente al iniciar un alquiler directo (4).
