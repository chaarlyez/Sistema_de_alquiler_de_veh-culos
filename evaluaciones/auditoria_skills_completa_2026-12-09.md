# Auditoría integral con skills — Grupo 3

## VeloRent · Sistema de Alquiler de Vehículos

**Ficha:** 3239137 — Análisis y Desarrollo de Software (ADSO)
**Fecha de auditoría:** 9 de diciembre de 2026
**Auditor:** Instructor (revisión basada en evidencias del repositorio)
**Alcance:** 13 skills configuradas + bloque 14 de síntesis y calificación

---

## 0. Ficha técnica y veredicto

| Campo | Valor |
| --- | --- |
| Grupo | 3 |
| Proyecto | VeloRent — Sistema de Alquiler de Vehículos |
| Repositorio | `https://github.com/chaarlyez/Sistema-de_alquiler_de_veh-culos` |
| Commit auditado | `a21ca39` (`main`) |
| Ramas remotas | 15 |
| Commits totales | 86 (primer commit 2026-08-12) |
| Ruta del código | `repositorio/` (raíz) |
| Stack declarado | Java 17 · Spring Boot 3.3.5 · Spring Web + Data JPA + Validation · PostgreSQL · Maven |
| Arquitectura | API REST en capas (Controller → Service → Repository → Model) + formulario público |
| Estado de fases | Fases 1–5 **cerradas**; Fase 6 **recién arrancada** (solo bootstrap) |
| Código de negocio existente | **Ninguno**: `RentalApplication` + 3 enums de estado |
| Pruebas | **Ninguna** (solo carpeta vacía con `.gitkeep`) |
| Prototipo | 50 pantallas HTML responsive + 38 capturas + guía de estilo |
| Documentación | 22 documentos Markdown; sin README raíz |

### Veredicto

> **🟠 EN DESARROLLO — 55/100**
>
> Las fases 1–5 son, con diferencia, **las mejores del curso**: requisitos completos, 23 diagramas UML con fuentes editables, DDL coherente y 50 pantallas navegables. Pero el **programa funcional (Fase 6) todavía no existe**: no hay entidades, repositorios, servicios, controladores, pruebas ni configuración de ejecución. La nota global mide el estado actual, no el potencial.

| Dimensión | Peso | Nota | Aporte |
| --- | ---: | ---: | ---: |
| Requisitos y alcance | 10% | 9,0 | 0,90 |
| Arquitectura y diseño | 10% | 6,0 | 0,60 |
| Backend / API | 12% | 2,0 | 0,24 |
| Base de datos | 12% | 8,0 | 0,96 |
| Frontend / UX | 10% | 8,0 | 0,80 |
| Seguridad | 12% | 3,0 | 0,36 |
| Pruebas y calidad | 12% | 2,0 | 0,24 |
| DevOps / despliegue | 8% | 3,0 | 0,24 |
| Documentación | 8% | 9,0 | 0,72 |
| Git y contribución | 6% | 8,0 | 0,48 |
| **Total** | **100%** |  | **5,54 → 55/100** |

### Lectura por bloques

| Bloque | Nota | Comentario |
| --- | ---: | --- |
| Fases 1–5 (análisis, diseño, BD, prototipo) | **88/100** | Nivel destacado; supera a varios grupos en rigor y evidencia |
| Fase 6 (programa funcional) | **8/100** | Solo bootstrap; sin funcionalidad ejecutable |
| **Global ponderado** | **55/100** | El peso de la implementación arrastra la nota |

---

## 1. `software-project-audit` — Auditoría integral del proyecto

### 1.1 Inventario de entregables

| Fase | Entregable | Formato | Estado |
| --- | --- | --- | --- |
| Fase 1 | Épicas, 24 historias, 63 puntos, mapa de historias | Markdown + Mermaid | ✅ Cerrada |
| Fase 2 | 58 RF, 9 RNF, 18 RN, 8 RE, criterios Given/When/Then | Markdown | ✅ Cerrada |
| Fase 3 | 23 diagramas UML (casos de uso, clases, secuencia, estados, actividades) | Markdown + `.mmd` | ✅ Cerrada |
| Fase 4 | Modelo ER + DDL/DML PostgreSQL (4 tablas) | `.md` + `.sql` | ✅ Cerrada |
| Fase 5 | 50 pantallas HTML responsive + 38 capturas + guía de estilo | HTML/CSS/JS + `.md` + `.png` | ✅ Cerrada |
| Fase 6 | Programa funcional | Java (solo bootstrap) | 🟠 Recién arrancada |
| Cambio 01 | Borrado lógico documentado en fases 1–4 | Markdown | ✅ Cerrado |

### 1.2 Hallazgos

| ID | Severidad | Hallazgo | Evidencia | Recomendación |
| --- | --- | --- | --- | --- |
| SPA-01 | **ALTA** | El programa funcional no existe: solo clase `main` y 3 enums | `src/main/java/com/vehiclerental/` (4 clases Java); `controller/`, `service/`, `repository/` solo con `.gitkeep` | Ejecutar el plan de Fase 6: entidades, repositorios, servicios y controladores |
| SPA-02 | MEDIA | No hay `README.md` en la raíz; el único punto de entrada es `CLAUDE.md` | `ls *.md` → solo `CLAUDE.md` | Crear README con instalación, ejecución, endpoints y estado |
| SPA-03 | MEDIA | No existen documentos de arquitectura, contrato de API, despliegue ni estrategia de pruebas para Fase 6 | `docs/06-programa-funcional/` solo contiene `00-asignacion.md` | Añadir `arquitectura.md`, `api.md`, `despliegue.md`, `pruebas.md` |
| SPA-04 | BAJA | `CLAUDE.md` afirma "Fase 5 EN CURSO" cuando el roadmap ya la cerró | `CLAUDE.md` línea 207 vs `docs/00-roadmap.md` línea 12 | Actualizar el estado persistente al iniciar cada fase |
| SPA-05 | OBSERVACIÓN | Disciplina de fases ejemplar: no se saltó a código antes de cerrar análisis y diseño | Historial de commits y roadmap | Mantener; es la principal fortaleza del grupo |

### 1.3 Juicio de la skill

Proyecto **muy bien planificado y documentado**, pero **no implementado**. La brecha entre el diseño (excelente) y el producto (inexistente) es el hallazgo central de toda la auditoría.

---

## 2. `requirements-audit` — Requisitos e historias de usuario

### 2.1 Cobertura declarada

| Elemento | Cantidad | Fuente |
| --- | ---: | --- |
| Épicas | 5 (E1–E5) | `docs/01-epicas-historias-usuario.md` |
| Historias de usuario | 24 (21 originales + 3 del cambio 01) | Fase 1 |
| Puntos de historia | 63 | Fase 1 |
| Requerimientos funcionales | 58 (RF01–RF58) | `docs/02-requerimientos.md` |
| Requerimientos no funcionales | 9 (RNF01–RNF09) | Fase 2 |
| Reglas de negocio | 18 (RN01–RN18) | Fase 2 |
| Restricciones | 8 (RE01–RE08) | Fase 2 |
| Criterios formales | Given/When/Then para RF críticos | Fase 2, sección 6 |

### 2.2 Trazabilidad por épica

| Épica | Historias | Puntos | RF asociados | Estado de implementación |
| --- | ---: | ---: | --- | --- |
| E1 Vehículos | 7 (US1.1–US1.7) | 17 | RF01–RF15, RF46–RF49 | ❌ 0% |
| E2 Clientes | 5 (US2.1–US2.5) | 10 | RF16–RF24, RF50–RF52 | ❌ 0% |
| E3 Reservas | 5 (US3.1–US3.5) | 14 | RF25–RF33, RF53 | ❌ 0% |
| E4 Alquileres | 5 (US4.1–US4.5) | 15 | RF34–RF41, RF54–RF57 | ❌ 0% |
| E5 Reserva pública | 2 (US5.1–US5.2) | 7 | RF42–RF45, RF58 | ❌ 0% |
| **Total** | **24** | **63** | **58** | **0%** |

### 2.3 Hallazgos

| ID | Severidad | Hallazgo | Evidencia | Recomendación |
| --- | --- | --- | --- | --- |
| REQ-01 | **ALTA** | Requisitos completos y bien redactados, pero **ninguno implementado** | `docs/02-requerimientos.md` vs código vacío | Convertir RF críticos en pruebas de aceptación ejecutables |
| REQ-02 | MEDIA | RNF03 (listados y disponibilidad < 2 s) no tiene escenario de medición ni volumen de prueba | Fase 2, RNF03 | Definir dataset (cientos de vehículos / miles de reservas) y medir p95 |
| REQ-03 | MEDIA | Los criterios de aceptación existen, pero no hay plan de pruebas que los conecte con casos ejecutables | Fase 2, sección 6; sin carpeta de tests | Crear matriz criterio → test → evidencia |
| REQ-04 | MEDIA | Decisiones 4–12 (reglas de negocio) siguen pendientes de resolución al arrancar Fase 6 | `docs/05-mockups/04-revision-integracion.md` sección 4; `docs/06.../00-asignacion.md` sección 3 | Resolver y registrar como ADR cortos antes de programar reservas |
| REQ-05 | BAJA | Error de redacción en RF38: "1 h 20 min" cuando son 2 horas | `04-revision-integracion.md` sección 3 | Corregir al tocar el documento |
| REQ-06 | OBSERVACIÓN | La privacidad del formulario público está bien pensada: no revela si el documento ya existe | `05-mockups/00-asignacion.md` línea 190 | Mantener la respuesta neutral también en la API |
| REQ-07 | OBSERVACIÓN | Requisitos y reglas se apoyan en investigación real (Localiza, Avis, Enterprise) | Fase 2, notas de RN12–RN14 | Fortaleza; citar la fuente en el código o en `api.md` |

### 2.4 Juicio de la skill

La especificación es **excelente**: historias con criterios, RF atómicos, reglas justificadas y restricciones explícitas. El problema no es la calidad de los requisitos, sino que **no hay producto que los cumpla todavía**.

---

## 3. `architecture-audit` — Análisis y diseño

### 3.1 Arquitectura documentada

```
Empleado (Postman/curl) ──► API REST /api/*
Cliente (navegador) ──────► Formulario público (UI mínima)
                                 │
                                 ▼
                        Controller → Service → Repository → Model
                                 │
                                 ▼
                         PostgreSQL (4 tablas)
```

**Decisiones documentadas:**

- Arquitectura en capas clásica, sin subpaquetes innecesarios.
- API REST para el back-office; formulario público como única UI obligatoria.
- Sin DTOs, sin Lombok, sin Flyway, sin autenticación: deuda técnica **explícita y justificada** para nivel junior.
- Nombres de código en inglés; documentación en español; tabla de equivalencias.
- `ddl-auto=update` en desarrollo, con recomendación futura de Flyway.
- 23 diagramas UML con fuente `.mmd` editable y regla de mantener fuente + bloque embebido en el mismo commit.
- Diagrama de clases integrado y ER integrado, revisados por los 3 integrantes.

### 3.2 Hallazgos

| ID | Severidad | Hallazgo | Evidencia | Recomendación |
| --- | --- | --- | --- | --- |
| ARC-01 | **ALTA** | La arquitectura está **diseñada en papel**, no implementada | Solo `RentalApplication` y enums; paquetes vacíos | Crear el esqueleto real y un primer flujo vertical (vehículos) |
| ARC-02 | MEDIA | Exponer entidades JPA como JSON sin DTOs facilita *mass assignment* y filtración de campos | `CLAUDE.md` sección 4 y RE05 | Si se mantiene la decisión, usar `@JsonIgnore`/vistas y listas blancas de campos |
| ARC-03 | MEDIA | `ddl-auto=update` no es reproducible ni auditable; el DDL de Fase 4 no se aplica desde la app | `application.properties.example` línea 14; `docs/04.../sql/01-ddl.sql` | Adoptar Flyway con `V1__schema.sql` y `ddl-auto=validate` |
| ARC-04 | MEDIA | No hay contrato de API documentado (endpoints, códigos, errores) | No existe `api.md` ni OpenAPI | Publicar OpenAPI o un Markdown con request/response |
| ARC-05 | BAJA | `@ControllerAdvice` único previsto, pero sin diseño de códigos de error | `CLAUDE.md` sección 6 | Definir 400/404/409/422 y formato de error |
| ARC-06 | OBSERVACIÓN | Separación por capas y convenciones de nombres claras | `CLAUDE.md` secciones 5–6 | Fortaleza; aplicar sin desviaciones |

### 3.3 Juicio de la skill

Diseño **coherente, simple y bien argumentado** para un MVP junior. El riesgo es que las simplificaciones (sin DTO, sin migraciones, sin auth) se mantengan en producción sin revisión.

---

## 4. `backend-api-audit` — Backend y API

### 4.1 Código existente (inventario real)

| Archivo | Líneas | Contenido |
| --- | ---: | --- |
| `RentalApplication.java` | 16 | `@SpringBootApplication` + `main` |
| `VehicleStatus.java` | 12 | `AVAILABLE`, `RENTED`, `MAINTENANCE`, `RETIRED` |
| `ReservationStatus.java` | 10 | `PENDING`, `CONFIRMED`, `CANCELLED` |
| `RentalStatus.java` | 11 | `ACTIVE`, `FINISHED`, `VOIDED` |
| `controller/.gitkeep`, `service/.gitkeep`, `repository/.gitkeep` | 0 | Vacíos |

### 4.2 Endpoints planificados (no implementados)

| Módulo | Endpoints previstos | Estado |
| --- | --- | --- |
| Vehículos | `GET/POST /api/vehicles`, `GET/PUT /api/vehicles/{id}`, baja/reactivación | ❌ |
| Clientes | `GET/POST /api/customers`, `GET/PUT /api/customers/{id}`, baja/reactivación | ❌ |
| Reservas | `GET/POST /api/reservations`, confirmar, cancelar | ❌ |
| Alquileres | `GET /api/rentals`, iniciar, finalizar, anular | ❌ |
| Público | búsqueda de disponibilidad + creación de reserva | ❌ |

### 4.3 Hallazgos

| ID | Severidad | Hallazgo | Evidencia | Recomendación |
| --- | --- | --- | --- | --- |
| API-01 | **ALTA** | No hay ningún endpoint, entidad, repositorio ni servicio | Paquetes vacíos | Implementar por verticales: Vehículos → Clientes → Reservas → Alquileres |
| API-02 | **ALTA** | No hay validación de entrada real; solo está prevista en el documento | `pom.xml` incluye Validation, pero no se usa | Añadir `@Valid`, `@NotBlank`, `@Positive`, `@Email` desde el primer endpoint |
| API-03 | MEDIA | Sin manejo de errores: no existe `@ControllerAdvice` | `src/main/java` sin clase de errores | Crear un advice único con formato estable |
| API-04 | MEDIA | Sin DTOs: el cliente podría enviar `id`, `status`, `active`, `totalAmount` | Decisión RE05 | Lista blanca de campos o DTOs mínimos para escritura |
| API-05 | MEDIA | Sin control de concurrencia para reservas; la regla RN12 se delegará al servicio | Fase 2 RN12; DDL sin exclusión | Usar transacción + bloqueo (`SELECT ... FOR UPDATE`) o exclusión en PostgreSQL |
| API-06 | BAJA | `pom.xml` usa Spring Boot 3.3.5 (versión de 2024) y deja un comentario "verificar la última" | `pom.xml` líneas 10–11 | Actualizar a la última 3.x estable y fijar versión |
| API-07 | OBSERVACIÓN | Convención REST plural y nombres en inglés bien definidos | `CLAUDE.md` sección 6 | Mantener al implementar |

### 4.4 Juicio de la skill

El backend es **una promesa bien documentada**, no una realidad. No se puede auditar seguridad, rendimiento ni correctitud de un código que aún no existe; lo que sí se puede evaluar es que el plan es claro y ejecutable.

---

## 5. `database-audit` — Base de datos

### 5.1 Estructura del DDL

| Elemento | Cantidad | Detalle |
| --- | ---: | --- |
| Tablas | 4 | `vehicles`, `customers`, `reservations`, `rentals` |
| Claves primarias | 4 | `BIGSERIAL` |
| Claves foráneas | 3 | `reservations` (2), `rentals` (3, una opcional) |
| UNIQUE | 3 | `license_plate`, `document_number`, `reservation_id` |
| CHECK | 9 | estados, fechas, baja lógica, monto |
| Índices | 5 | estado, apellido, solapamiento, alquiler por vehículo/estado, cliente |
| Tablas de auditoría | 0 | Sin `created_at`/`updated_at` |

### 5.2 Fortalezas verificadas

- `chk_vehicles_retired`: un vehículo `RETIRED` siempre tiene `deactivated_at`, y uno activo nunca.
- `chk_customers_active`: coherencia entre `active` y `deactivated_at`.
- `chk_reservations_dates`: `end_date > start_date`.
- `chk_rentals_voided`: un alquiler anulado no tiene devolución ni monto.
- `rentals.reservation_id UNIQUE`: refuerza la multiplicidad 0..1–0..1 de RN04.
- Índice `(vehicle_id, start_date, end_date)` para la consulta de solapamiento.
- DML coherente con el DDL y con los mockups (patentes, clientes, montos).
- Script probado en PostgreSQL vía PGlite (declarado en `CLAUDE.md`).

### 5.3 Hallazgos

| ID | Severidad | Hallazgo | Evidencia | Recomendación |
| --- | --- | --- | --- | --- |
| DBA-01 | **ALTA** | La regla de no solapamiento (RN12) **no está garantizada por la base**: dos filas con rangos superpuestos son válidas | `01-ddl.sql` no tiene restricción de exclusión | Añadir `EXCLUDE USING gist (vehicle_id WITH =, daterange(start_date, end_date, '[]') WITH &&)` en PostgreSQL |
| DBA-02 | MEDIA | No hay migraciones: el esquema no se aplica desde la aplicación | `ddl-auto=update`; DDL solo manual | Flyway/Liquibase con `V1__schema.sql` |
| DBA-03 | MEDIA | Faltan índices para filtros frecuentes por cliente/estado en reservas | Solo índice por vehículo/fechas | Añadir `(customer_id)` y `(status)` si se filtran |
| DBA-04 | MEDIA | Sin columnas de auditoría (`created_at`, `updated_at`, `created_by`) | DDL | Añadir marcas temporales; el negocio lo necesita para reclamos |
| DBA-05 | BAJA | Sin `CHECK` de precio positivo ni año razonable | `price_per_day` y `year` sin restricción | `CHECK (price_per_day > 0)` y `CHECK (year BETWEEN 1950 AND 2100)` |
| DBA-06 | BAJA | El borrado lógico no está protegido a nivel de BD: un `DELETE` físico sería posible | Sin triggers ni permisos restringidos | Revocar `DELETE` al usuario de la app o añadir trigger de bloqueo |
| DBA-07 | BAJA | `rentals.total_amount` es editable y no se deriva de días × precio | DDL + RN05 | Calcular en servicio y, si se puede, con `GENERATED` o trigger |
| DBA-08 | OBSERVACIÓN | DDL y DML están separados, ordenados por dependencias y comentados | `01-ddl.sql`, `02-dml.sql` | Fortaleza; conservar |

### 5.4 Juicio de la skill

Modelo **bien pensado y coherente**, con buen uso de CHECK e índices. La debilidad crítica es que la regla más importante del negocio (no sobreventa) queda **solo en la capa de servicio**, que aún no existe.

---

## 6. `frontend-audit` — Interfaz y experiencia

### 6.1 Inventario del prototipo

| Elemento | Cantidad | Evidencia |
| --- | ---: | --- |
| Pantallas HTML | 50 | `docs/05-mockups/prototipo/*.html` |
| Capturas | 38 | `docs/05-mockups/capturas/*.png` |
| CSS compartido | 28 KB | `estilos.css` |
| Validación JS | 145 líneas | `validacion.js` |
| Guía de estilo | 1 documento + 1 página viva | `guia-de-estilo.md`, `guia-estilo.html` |
| Diagramas de navegación | 5 | `docs/05-mockups/fuentes/*.mmd` |
| Anchos revisados | 375 px y 1280 px | Revisión de integración |

### 6.2 Cobertura funcional del prototipo

| Sección | Pantallas principales | Estados especiales |
| --- | --- | --- |
| Vehículos | listado, alta, baja, reactivar, disponibilidad | vacío, error, sin disponibilidad |
| Clientes | listado, alta, baja, reactivar | vacío, error |
| Reservas | listado, nueva, confirmar, cancelar | vacío, error, bloqueada |
| Alquileres | listado, iniciar, finalizar, anular, historial | vacío, error, confirmación |
| Público | buscar, resultados, datos, confirmación | sin resultados, no disponible, error |

### 6.3 Hallazgos

| ID | Severidad | Hallazgo | Evidencia | Recomendación |
| --- | --- | --- | --- | --- |
| FE-01 | **FORTALEZA** | Prototipo completo, navegable y coherente con los datos de la BD | 50 pantallas; revisión de integración sección 1 | Usarlo como especificación visual de Fase 6 |
| FE-02 | MEDIA | Es un prototipo estático: no hay frontend real ni integración con la API | No hay plantillas ni framework en `src/main/resources` | Definir si el back-office será API pura o UI; para el público, elegir tecnología |
| FE-03 | MEDIA | Cero atributos ARIA en las pantallas revisadas | `grep -c 'aria-'` = 0 en formularios | Añadir `aria-describedby`, `aria-invalid`, `role="alert"` en errores |
| FE-04 | MEDIA | Sin pruebas automáticas de accesibilidad ni contraste | No hay axe/Lighthouse en el repo | Ejecutar axe y documentar resultados |
| FE-05 | BAJA | Tipografía Playfair por `@import` de Google Fonts | `estilos.css` / guía de estilo | Self-host de la fuente o fallback ya previsto |
| FE-06 | BAJA | Etiquetas presentes, pero sin verificación de asociación `label for`/`id` en todas las pantallas | 5 `<label>` en el formulario público | Validar asociación y foco |
| FE-07 | OBSERVACIÓN | Patrón `data-label` para tablas responsive y plantillas reutilizables | `vehiculos-listado.html` (20), `reservas-listado.html` (21) | Fortaleza; conservar |

### 6.4 Juicio de la skill

El prototipo es **el activo más valioso del grupo**: cubre todos los flujos, incluye estados de error y se ve como un producto coherente. No es software, pero es una base de diseño excelente.

---

## 7. `git-contribution-audit` — Evolución y aportes

### 7.1 Evidencia de Git

| Métrica | Valor |
| --- | --- |
| Commits totales | 86 |
| Primer commit | 2026-08-12 |
| Ramas remotas | 15 |
| Pull Requests fusionados | #1 a #13 |
| Contribuyentes | 4 identidades |
| Aportes | chaarlyez 55; CarlosMarioCardona97 16; Johann Tafur 11 (3 alias); Cristofer Lozano 7 |

### 7.2 Hallazgos

| ID | Severidad | Hallazgo | Evidencia | Recomendación |
| --- | --- | --- | --- | --- |
| GIT-01 | **FORTALEZA** | Trabajo por ramas por integrante, PRs revisados y merges documentados | `git log`, 13 PRs | Mantener el flujo en Fase 6 |
| GIT-02 | MEDIA | El cierre de Fase 5 concentra decenas de commits el mismo día (2026-12-02) | `git log --date=short` | Distribuir el trabajo durante la fase, no al final |
| GIT-03 | MEDIA | Identidades duplicadas: Johann aparece con 3 nombres; hay un cuarto contribuyente (Cristofer Lozano) no listado en la asignación | `git shortlog -sne --all`; `docs/06.../00-asignacion.md` | Unificar identidades y aclarar el rol de Cristofer |
| GIT-04 | MEDIA | Ramas de Fase 5 ya integradas siguen abiertas (`*-fase5-*`, `*-resolver-pr5`) | `git branch -a` | Cerrar/eliminar ramas obsoletas |
| GIT-05 | BAJA | No se verifica protección de `main` desde el clon | `docs/05.../00-asignacion.md` | Activar branch protection |
| GIT-06 | OBSERVACIÓN | Mensajes con prefijos `feat`, `docs`, `fix` y alcance claro | `git log` | Fortaleza; mantener convención |

### 7.3 Juicio de la skill

Historial **sano y trazable**, con colaboración real y PRs. Los problemas son de higiene (identidades, ramas viejas) y de concentración temporal del trabajo.

---

## 8. `testing-audit` — Pruebas y calidad

### 8.1 Estado real

| Elemento | Estado |
| --- | --- |
| Pruebas unitarias | ❌ Ninguna |
| Pruebas de integración | ❌ Ninguna |
| Pruebas de API | ❌ Ninguna |
| Pruebas E2E | ❌ Ninguna |
| Pruebas del prototipo | ⚠️ Validación manual (8 formularios, 375/1280 px) |
| Estrategia de pruebas | ❌ No documentada |
| CI | ❌ No existe |

### 8.2 Hallazgos

| ID | Severidad | Hallazgo | Evidencia | Recomendación |
| --- | --- | --- | --- | --- |
| TEST-01 | **ALTA** | No hay ni una prueba automatizada | `src/test/java/com/vehiclerental/` solo `.gitkeep` | Empezar por tests de servicio para RN12, RN13 y RN14 |
| TEST-02 | **ALTA** | No hay estrategia de pruebas ni criterio de cobertura | No existe `docs/pruebas.md` | Documentar pirámide, herramientas y umbral |
| TEST-03 | MEDIA | Los criterios de aceptación de Fase 2 son una buena base, pero no se convirtieron en casos | `docs/02-requerimientos.md` sección 6 | Mapear cada criterio a un test concreto |
| TEST-04 | MEDIA | `validacion.js` valida formularios del prototipo, pero no es una suite de pruebas | `prototipo/validacion.js` (145 líneas) | No confundir validación de UI con pruebas de software |
| TEST-05 | BAJA | Sin CI que ejecute `mvn test` | No hay `.github/workflows` | Añadir pipeline mínimo |
| TEST-06 | OBSERVACIÓN | El DDL se probó en PostgreSQL real (PGlite) antes de cerrar Fase 4 | `CLAUDE.md` sección 9 | Fortaleza; repetir con Testcontainers en Fase 6 |

### 8.3 Juicio de la skill

Es el **punto más débil** del proyecto junto con el backend. La cultura de verificación existe en el prototipo y en el DDL, pero no se trasladó al código.

---

## 9. `security-devops-audit` — Seguridad y operación

### 9.1 Controles declarados

| Control | Estado | Evidencia |
| --- | --- | --- |
| Autenticación | ❌ Ausente por decisión de alcance | RE03; `CLAUDE.md` sección 7 |
| Autorización / roles | ❌ Ausente | RE03 |
| CSRF | ❌ No aplica sin sesión, pero tampoco hay protección | Sin Spring Security en `pom.xml` |
| Validación de entrada | ⚠️ Prevista, no implementada | `pom.xml` incluye Validation |
| HTTPS | ❌ No definido | Sin configuración |
| Secretos en Git | ✅ Bien: `.gitignore` excluye `application.properties` y `.env` | `.gitignore` |
| Contraseña de BD por defecto | ⚠️ `postgres/postgres` en el ejemplo | `application.properties.example` |
| Migraciones | ❌ `ddl-auto=update` | `application.properties.example` |
| Docker / CI | ❌ No existen | Sin `Dockerfile`, `compose`, `.github` |

### 9.2 Hallazgos

| ID | Severidad | Hallazgo | Evidencia | Recomendación |
| --- | --- | --- | --- | --- |
| SEC-01 | **ALTA** | Todo el sistema es público: cualquier persona puede listar, crear y modificar vehículos, clientes, reservas y alquileres | RE03; API sin auth | Aceptable solo para el MVP académico; para uso real, añadir auth y roles antes de exponer |
| SEC-02 | **ALTA** | Sin DTOs, la API expondría documento, email y teléfono de todos los clientes, y aceptaría campos internos | RE05; `CLAUDE.md` sección 7 | DTOs de entrada/salida o listas blancas; no serializar entidades completas |
| SEC-03 | **ALTA** | El formulario público no tiene *rate limiting* ni CAPTCHA: spam masivo de reservas y creación de clientes | No implementado | Añadir límite por IP y verificación (hCaptcha/Turnstile) |
| SEC-04 | MEDIA | `ddl-auto=update` y `show-sql=true` en el ejemplo pueden filtrar SQL y alterar el esquema en producción | `application.properties.example` líneas 14–16 | `validate` en prod y `show-sql=false` |
| SEC-05 | MEDIA | Contraseña de ejemplo `postgres/postgres` | `application.properties.example` línea 9 | Forzar variables de entorno y documentar |
| SEC-06 | MEDIA | Sin cabeceras de seguridad ni CORS definido | Sin Spring Security | Definir CSP, `X-Content-Type-Options`, CORS restrictivo |
| SEC-07 | MEDIA | Sin escaneo de dependencias ni secretos en CI | Sin workflows | Añadir Dependency-Check y gitleaks |
| SEC-08 | BAJA | Sin Docker ni entorno reproducible | Sin `Dockerfile`/`compose` | Añadir `compose.yaml` con PostgreSQL y la app |
| SEC-09 | OBSERVACIÓN | `.gitignore` protege credenciales correctamente | `.gitignore` | Fortaleza |

### 9.3 Juicio de la skill

La seguridad **no existe por diseño**, y el documento lo declara con honestidad (RE03). El riesgo es que el MVP se exponga sin revisar las decisiones de alcance. La privacidad de datos personales es el punto más delicado.

---

## 10. `documentation-audit` — Documentación

### 10.1 Documentos disponibles

| Documento | Contenido | Calidad |
| --- | --- | --- |
| `CLAUDE.md` | Contexto persistente, stack, convenciones, estado | Alta (pero desactualizado) |
| `docs/00-roadmap.md` | Estado de las 6 fases y reparto | Alta |
| `docs/01-epicas-historias-usuario.md` | 5 épicas, 24 HU, 63 pts, dependencias | Alta |
| `docs/02-requerimientos.md` | 58 RF, 9 RNF, 18 RN, 8 RE, criterios | Alta |
| `docs/03-uml/` | 23 diagramas + fuentes `.mmd` + revisión | Alta |
| `docs/04-base-de-datos/` | Modelo, DDL, DML, revisión | Alta |
| `docs/05-mockups/` | 50 pantallas, guía de estilo, capturas, revisión | Alta |
| `docs/06-programa-funcional/00-asignacion.md` | Plan de Fase 6 y reparto | Media |
| `docs/cambios/01-borrado-logico.md` | Cambio transversal documentado en 4 fases | Alta |

### 10.2 Hallazgos

| ID | Severidad | Hallazgo | Evidencia | Recomendación |
| --- | --- | --- | --- | --- |
| DOC-01 | **FORTALEZA** | Documentación de fases 1–5 completa, coherente y con revisión cruzada | 22 documentos; `04-revision-integracion.md` firmados por los 3 | Usar como modelo para otros grupos |
| DOC-02 | **ALTA** | No hay README raíz | `ls *.md` → solo `CLAUDE.md` | Crear README con propósito, stack, ejecución, endpoints y estado |
| DOC-03 | **ALTA** | Faltan documentos de Fase 6: arquitectura, API, despliegue y pruebas | `docs/06.../` solo tiene asignación | Crear antes de programar |
| DOC-04 | MEDIA | `CLAUDE.md` dice "Fase 5 EN CURSO" y el roadmap dice cerrada | `CLAUDE.md` línea 207; `00-roadmap.md` línea 12 | Actualizar el contexto persistente al cerrar cada fase |
| DOC-05 | MEDIA | No hay manual de usuario | — | Crear con capturas del prototipo |
| DOC-06 | BAJA | No hay `CHANGELOG` ni registro de versiones | — | Añadir changelog por fase |
| DOC-07 | OBSERVACIÓN | Los documentos declaran límites y no sobreafirman | `04-revision-integracion.md` sección 3 | Fortaleza |

### 10.3 Juicio de la skill

Documentación **sobresaliente en análisis y diseño**. La deuda está en la documentación **operativa** (cómo se ejecuta, cómo se prueba, cómo se despliega), que es justo la que necesita la Fase 6.

---

## 11. `browser` — Verificación en navegador

| Aspecto | Resultado declarado | Evidencia |
| --- | --- | --- |
| Pantallas revisadas | 50 | `05-mockups/04-revision-integracion.md` |
| Anchos | 375 px y 1280 px | Sección 1, punto 7 |
| Desbordes | Ninguno | Sección 1, punto 7 |
| Links rotos | Ninguno | Sección 1, punto 5 |
| Formularios inválidos | 8 probados, todos bloquean envío | Sección 1, punto 8 |
| Recorridos guiados | 4 | `mapa-prototipo.html` |
| Capturas | 38 | `capturas/*.png` |
| Validación JS | 145 líneas | `validacion.js` |

### Hallazgos

| ID | Severidad | Hallazgo | Recomendación |
| --- | --- | --- | --- |
| BRO-01 | **FORTALEZA** | Revisión manual sistemática y documentada de las 50 pantallas | Conservar como regresión visual |
| BRO-02 | MEDIA | No hay verificación automatizada (Playwright/Cypress) ni en CI | Añadir pruebas E2E cuando exista la app |
| BRO-03 | MEDIA | Sin revisión con lector de pantalla, teclado completo, zoom 200% ni alto contraste | Ejecutar axe + pruebas manuales |
| BRO-04 | BAJA | Dependencia de Google Fonts para la tipografía de títulos | Self-host o fallback documentado |
| BRO-05 | OBSERVACIÓN | El prototipo no implementa lógica; los errores son estáticos | Correcto para Fase 5, no confundir con pruebas |

**Juicio:** evidencia de navegador **muy completa para un prototipo**, pero no sustituye pruebas de la aplicación real.

---

## 12. `opencode` — Contexto persistente y colaboración asistida

| Aspecto | Estado |
| --- | --- |
| Archivo de contexto | ✅ `CLAUDE.md` (302 líneas) |
| `AGENTS.md` / `CONTRIBUTING.md` | ❌ No existen |
| Comandos reproducibles | ⚠️ Parciales (Maven, PostgreSQL, sin scripts) |
| Estado actualizado | ❌ Desactualizado (Fase 5 "en curso") |
| Dependencia de herramientas de IA | Ninguna en el código |

### Hallazgos

| ID | Severidad | Hallazgo | Recomendación |
| --- | --- | --- | --- |
| OC-01 | **FORTALEZA** | `CLAUDE.md` documenta stack, convenciones, deuda técnica y estado | Mantener y actualizar |
| OC-02 | MEDIA | El archivo está desactualizado y mezcla estado con decisiones | Separar `ESTADO.md` de `CLAUDE.md` |
| OC-03 | MEDIA | Sin `AGENTS.md`/`CONTRIBUTING.md`; un colaborador nuevo no sabe cómo levantar el proyecto | Añadir guía corta con comandos |
| OC-04 | BAJA | Sin `Makefile`/scripts de arranque | Añadir `run.sh`/`run.ps1` |

**Juicio:** el contexto persistente es una **buena práctica poco común**; el problema es que se quedó atrás respecto al roadmap.

---

## 13. `report` — Evidencias y capacidad de reporte

| Evidencia | Contenido | Calidad |
| --- | --- | --- |
| `docs/03-uml/fuentes/*.mmd` | 23 fuentes editables | Alta |
| `docs/05-mockups/fuentes/*.mmd` | 5 diagramas de navegación | Alta |
| `docs/05-mockups/capturas/*.png` | 38 capturas web/móvil | Alta |
| `docs/04-base-de-datos/sql/` | DDL + DML ejecutables | Alta |
| Revisiones de integración | Fases 3, 4 y 5 con checklist y firmas | Alta |
| Historial Git | 86 commits, 13 PRs | Alta |
| Informe de pruebas | ❌ No existe | Baja |
| Gestión de incidencias | ❌ No usa issues | Baja |

### Hallazgos

| ID | Severidad | Hallazgo | Recomendación |
| --- | --- | --- | --- |
| REP-01 | **FORTALEZA** | Evidencias editables, capturas y revisiones firmadas | Mantener el estándar |
| REP-02 | **ALTA** | No hay informe de ejecución de pruebas ni resultados de `mvn test` | Crear `docs/pruebas.md` con resultados |
| REP-03 | MEDIA | No se usan issues ni tablero para defectos | Abrir issues con plantilla |
| REP-04 | BAJA | No hay métricas de esfuerzo real vs. estimado | Registrar por historia |

**Juicio:** capacidad de evidencia **excelente en diseño**, inexistente en ejecución.

---

## 14. Síntesis, calificación y plan de mejora

### 14.1 Fortalezas principales

1. **Requisitos de nivel profesional:** 24 historias, 58 RF, 18 reglas justificadas con investigación real y criterios Given/When/Then.
2. **UML completo y editable:** 23 diagramas con fuente `.mmd`, integración revisada y corregida tras observaciones del instructor.
3. **Base de datos coherente:** 4 tablas, 9 CHECK, 3 UNIQUE, índices de solapamiento y DML consistente con los mockups.
4. **Prototipo excepcional:** 50 pantallas responsive, 38 capturas, guía de estilo, estados de error y flujo público completo.
5. **Disciplina de fases y trabajo en equipo:** PRs, revisiones cruzadas y decisiones registradas.

### 14.2 Riesgos priorizados

| Prioridad | Riesgo | Impacto | Acción |
| --- | --- | --- | --- |
| **P0** | No hay backend ni entidades | El MVP no existe | Implementar Vehículos → Clientes → Reservas → Alquileres |
| **P0** | No hay pruebas | Sin red de seguridad | Tests de RN12, RN13, RN14 desde el primer servicio |
| **P1** | Doble reserva por carrera | Sobreventa real | Transacción + bloqueo o `EXCLUDE` en PostgreSQL |
| **P1** | Sin DTOs / *mass assignment* | Datos manipulables | DTOs de escritura o listas blancas |
| **P1** | Formulario público sin límite | Spam y creación masiva de clientes | Rate limit + CAPTCHA |
| **P1** | `ddl-auto=update` | Esquema impredecible | Flyway + `validate` |
| **P2** | Sin README ni docs de Fase 6 | Bloqueo de onboarding | README + arquitectura + API + pruebas |
| **P2** | Sin CI/Docker | Despliegue manual y frágil | Pipeline y compose |
| **P2** | Accesibilidad sin ARIA | Exclusión de usuarios | axe + revisión manual |
| **P3** | Identidades Git duplicadas | Métricas y autoría | Unificar `user.name`/`user.email` |

### 14.3 Plan de mejora sugerido (4 semanas)

| Semana | Objetivo | Entregable verificable |
| --- | --- | --- |
| 1 | Vertical de Vehículos + configuración Flyway | Entidad, repo, service, controller, tests, `V1__schema.sql` |
| 2 | Clientes + Reservas con validación de solapamiento | CRUD + RN12 con prueba de concurrencia |
| 3 | Alquileres + formulario público | Inicio/fin/anulación, cálculo RN13, UI mínima conectada |
| 4 | Calidad y operación | Tests E2E, ZAP, CI, Docker, README y manual |

### 14.4 Calificación final

| Criterio | Valor |
| --- | --- |
| Nota numérica | **55/100** |
| Veredicto | **🟠 EN DESARROLLO** |
| Comentario | Fases 1–5 de altísima calidad (88/100); Fase 6 apenas iniciada (8/100). Si se implementa el núcleo con pruebas, el proyecto puede superar 85/100 sin rehacer el diseño. |

---

## Anexo A — Pruebas defensivas, *rate limiting*, DDoS controlado y validación de datos

El diseño detallado está en el documento hermano:

`evaluaciones/pruebas_defensivas_rate_limite_2026-12-09.md`

Resumen:

| Prueba | Objetivo | Límite actual | Resultado esperado |
| --- | --- | --- | --- |
| Spam del formulario público | Abuso de reservas | **No implementado** | Hallazgo SEC-03 |
| *Mass assignment* | Alterar estado/monto | **No implementado** | Hallazgo SEC-02 |
| Enumeración de clientes | Exposición de PII | **No implementado** | Hallazgo SEC-02 |
| IDOR | Acceso a recursos ajenos | Sin auth por diseño | Hallazgo SEC-01 |
| Inyección SQL | Consultas parametrizadas | JPA (aún sin código) | Sin error 500 |
| XSS | Escape de datos | Sin UI real | Sin ejecución de script |
| CSRF | Peticiones cruzadas | Sin Spring Security | Hallazgo SEC-06 |
| Doble reserva concurrente | RN12 bajo carrera | Solo en servicio | Una sola reserva |
| Precio/año inválidos | Validación de datos | Sin CHECK | 400 |
| Carga 10/50/100 | RNF03 (< 2 s) | Sin medición | p95 registrado |
| Borrado físico | RN15 | Sin protección DB | `DELETE` bloqueado |
| Cabeceras | Endurecimiento HTTP | Sin configurar | Hallazgo SEC-06 |

**Nota ética:** todas las pruebas se ejecutan **solo en local** (`localhost`), contra PostgreSQL de desarrollo y datos de ejemplo. No se ejecutaron en esta auditoría porque el proyecto aún no tiene endpoints; el documento anexo deja comandos y criterios listos para cuando exista el primer CRUD.

---

## Anexo B — Método y limitaciones de esta auditoría

- Se revisaron 155 archivos: 22 documentos Markdown, 4 tablas SQL, 23 fuentes UML, 50 pantallas HTML, 38 capturas, `pom.xml`, `.gitignore` y el código Java existente.
- Se inspeccionaron 86 commits, 15 ramas y 13 PRs.
- Se verificaron conteos reales: 4 tablas, 9 CHECK, 5 índices, 3 UNIQUE, 50 pantallas, 38 capturas, 23 `.mmd` UML y 5 `.mmd` de navegación.
- **No se ejecutó** `mvn test` ni la aplicación: no hay código de negocio ni pruebas que ejecutar.
- Las afirmaciones de pruebas del DDL en PGlite y de revisión del prototipo se toman de la documentación del grupo, no de una ejecución propia.
- No se realizaron pruebas de penetración ni de carga; el Anexo A las define para ejecución local.

---

*Informe generado el 9 de diciembre de 2026 para la ficha 3239137 — ADSO. Grupo 7 excluido por cancelación del proyecto.*
