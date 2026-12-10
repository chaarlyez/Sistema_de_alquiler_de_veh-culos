# Informe de remediación — auditoría del 2026-12-09

Respuesta del Grupo 3 a la auditoría integral (`auditoria_skills_completa_2026-12-09.md`) y al plan
de pruebas defensivas (`pruebas_defensivas_rate_limite_2026-12-09.md`).

> **Contexto importante:** la auditoría se hizo sobre el commit `a21ca39` de `main`, **anterior** al
> núcleo de la Fase 6 (PR #14) y a este trabajo de endurecimiento. Por eso varios hallazgos "no hay
> backend" ya estaban resueltos en una rama sin mergear. Este informe refleja el estado tras el
> núcleo **más** la rama `chaarlyez-fase6-hardening`.

Leyenda: ✅ resuelto · 🟡 parcial / mitigado · ⬜ fuera del alcance de este PR (proceso de equipo,
Fase 5 o deuda explícita documentada).

## Prioridades P0–P1 del plan de mejora

| Riesgo (auditoría §14.2 / plan §5) | Estado | Cómo se resolvió | Evidencia |
|---|---|---|---|
| P0 No hay backend/entidades | ✅ | Núcleo (Reservas/Alquileres/público) + CRUD de Vehículos y Clientes | código `src/main`, `02-api.md` |
| P0 No hay pruebas | ✅ | 35 unitarias (RN12/13/14, decisiones, CRUD) | `mvn test`, `03-pruebas.md` |
| P1 Doble reserva por carrera | ✅ | `EXCLUDE USING gist` en BD + validación en servicio | D-05, D-15 |
| P1 Mass assignment (sin DTO) | ✅ | DTOs de entrada/salida + `ApiMapper` | D-02 |
| P1 Formulario público sin límite | ✅ | `RateLimitFilter` por IP (429) | D-01 |
| P1 `ddl-auto=update` | ✅ | Flyway + `validate` | V1/V2, arranque |
| P1 CHECK precio/año | ✅ | `chk_vehicles_price_positive`, `chk_vehicles_year_range` + `@Valid` | D-14, D-08 |

## Detalle por hallazgo

### Auditoría del proyecto y requisitos
| ID | Estado | Nota |
|---|---|---|
| SPA-01 programa funcional | ✅ | Núcleo + CRUD + endurecimiento |
| SPA-02 / DOC-02 README | ✅ | `README.md` en la raíz |
| SPA-03 / DOC-03 docs Fase 6 | ✅ | `docs/06-programa-funcional/01..04` |
| SPA-04 / DOC-04 / OC-02 CLAUDE.md desactualizado | ✅ | Actualizado (estado Fase 6, paquete `com.vehiclerental`) |
| REQ-01 requisitos sin implementar | ✅ | Implementados; criterios mapeados a tests |
| REQ-02 RNF03 sin medición | ✅ | Medido con 306 vehículos / 3.007 reservas: p95 < 2 s en todos los escenarios (c=10/50/100). Evidencia `evidencias/rendimiento_rnf03_2026-12-10.txt` |
| REQ-03 criterios↔tests | ✅ | Matriz en `03-pruebas.md` §2 |
| REQ-04 decisiones 4–12 | ✅ | Implementadas (arquitectura §6) |
| REQ-05 error redacción RF38 | ⬜ | Corrección de documento de Fase 2 (dueño del doc) |

### Arquitectura y API
| ID | Estado | Nota |
|---|---|---|
| ARC-01 arquitectura en papel | ✅ | Implementada en capas |
| ARC-02 / API-04 / SEC-02 sin DTOs | ✅ | DTOs + mapper; no se serializan entidades |
| ARC-03 / DBA-02 sin migraciones | ✅ | Flyway (`V1`, `V2`), `validate` |
| ARC-04 sin contrato de API | ✅ | `02-api.md` |
| ARC-05 / API-03 sin manejo de errores | ✅ | `GlobalExceptionHandler` (`ApiError`) |
| API-01 sin endpoints | ✅ | 4 módulos REST + público |
| API-02 sin validación | ✅ | `@Valid` + Bean Validation |
| API-05 sin control de concurrencia | ✅ | Transacción + `EXCLUDE` |
| API-06 Spring Boot 3.3.5 | 🟡 | Versión fijada para build reproducible; subir a la última 3.x estable queda como deuda |

### Base de datos
| ID | Estado | Nota |
|---|---|---|
| DBA-01 solapamiento no en BD | ✅ | `EXCLUDE USING gist` |
| DBA-03 índices faltantes | ✅ | `idx_reservations_customer`, `idx_reservations_status` |
| DBA-04 sin columnas de auditoría | ✅ | `created_at`/`updated_at` |
| DBA-05 sin CHECK precio/año | ✅ | Dos CHECK nuevos |
| DBA-06 borrado físico posible | ✅ | Trigger `block_physical_delete` |
| DBA-07 total_amount editable | ✅ | Se calcula en el servicio (RN13); el cliente no lo envía |

### Pruebas, seguridad y DevOps
| ID | Estado | Nota |
|---|---|---|
| TEST-01 sin pruebas | ✅ | 35 unitarias |
| TEST-02 sin estrategia | ✅ | `03-pruebas.md` |
| TEST-03 criterios sin casos | ✅ | Matriz criterio→test |
| TEST-05 sin CI | ✅ | `.github/workflows/ci.yml` |
| TEST-06 Testcontainers | ⬜ | Deuda: integración con PostgreSQL real |
| SEC-01 todo público sin auth | ⬜ | Aceptado por diseño (RE03); auth/roles = deuda futura |
| SEC-03 sin rate limit | ✅ | `RateLimitFilter`; CAPTCHA queda como deuda |
| SEC-04 ddl update / show-sql | ✅ | `validate`, `show-sql=false` |
| SEC-05 contraseña de ejemplo | ✅ | Credenciales por variables de entorno |
| SEC-06 sin cabeceras / CORS | ✅ | `SecurityHeadersFilter` + `WebConfig` (CORS) |
| SEC-07 sin escaneo de deps/secretos | 🟡 | CI corre pruebas; Dependency-Check/gitleaks = mejora señalada |
| SEC-08 sin Docker | ✅ | `Dockerfile` + `compose.yaml` |
| REP-02 sin informe de pruebas | ✅ | `03-pruebas.md` + `evidencias/` |

### Fuera del alcance de este PR (proceso de equipo / Fase 5)
- FE-03/FE-04, BRO-02/BRO-03: accesibilidad (ARIA, axe) y E2E del prototipo — corresponden a la
  Fase 5 y al equipo de front.
- GIT-03/GIT-04/GIT-05: unificar identidades de git, cerrar ramas viejas y activar branch protection
  — configuración del repositorio/equipo.
- REP-03/REP-04, DOC-05/DOC-06, OC-03: issues/tablero, manual de usuario con capturas, CHANGELOG,
  `CONTRIBUTING.md` — mejoras de proceso/documentación; el `README.md` ya cubre cómo levantar y usar.

## Cómo reproducir la evidencia

```bash
mvn test                                   # 35 unitarias en verde
mvn spring-boot:run                        # levantar la app (otra terminal)
bash evaluaciones/pruebas/defensivas.sh    # pruebas defensivas D-01..D-16
```

Salida registrada en `evaluaciones/evidencias/resultados_2026-12-10.txt`.
