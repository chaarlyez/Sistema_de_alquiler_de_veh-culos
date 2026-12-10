# Fase 6 — Estrategia y resultados de pruebas

> Documento pedido por la auditoría (hallazgos TEST-01, TEST-02, REP-02).

## 1. Pirámide de pruebas

| Nivel | Herramienta | Qué cubre | Estado |
|---|---|---|---|
| Unitarias de servicio | JUnit 5 + Mockito | Reglas de negocio (RN12/13/14, decisiones 4–12, CRUD). Sin BD. | ✅ 35 casos |
| Defensivas / seguridad | `curl` + `psql` (local) | Las 16 pruebas del plan del instructor (D-01…D-16). | ✅ ejecutadas, evidencia en `evaluaciones/evidencias/` |
| Integración (futuro) | Testcontainers | Flujo completo contra PostgreSQL real. | Pendiente (deuda registrada) |

Las unitarias corren con `mvn test` y en CI (GitHub Actions) en cada push/PR; no necesitan base de
datos, así que son rápidas y deterministas.

## 2. Cobertura de reglas de negocio (unitarias)

| Regla / decisión | Prueba |
|---|---|
| RN12 — no solapamiento → 409 | `ReservationServiceTest.create_withOverlap_throwsConflict` |
| Reserva no puede iniciar en el pasado (dec. 9) | `create_withStartDateInThePast_throwsBadRequest` |
| Vehículo en mantenimiento no reservable (dec. 6) | `create_whenVehicleInMaintenance_throwsBadRequest` |
| Fin debe ser posterior al inicio (RF26) | `create_whenEndNotAfterStart_throwsBadRequest` |
| Alta pública: reutiliza/reactiva cliente (dec. 12) | `createPublic_*` |
| RN13 — monto con redondeo y mínimo un día (dec. 7) | `RentalServiceTest.finish_computesAmountRoundingUpPartialDays...` |
| RN14 — bloqueo por no disponible / alquiler activo | `startDirect_vehicleNotAvailable...`, `startDirect_vehicleWithActiveRental...` |
| RN18 — anulado sin monto ni devolución | `voidRental_clearsAmountAndReleasesVehicle` |
| RF46 — baja de vehículo bloqueada | `VehicleServiceTest.deactivate_withBlockingReservation...` |
| Documento duplicado / baja de cliente | `CustomerServiceTest.*` |

## 3. Resultado de la última corrida (2026-12-10)

```
Tests run: 35, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS
```

## 4. Pruebas defensivas (plan D-01…D-16 del instructor)

Ejecutadas en local contra `velorent_test` con datos de ejemplo. Script reproducible en
`evaluaciones/pruebas/defensivas.sh`; salida en `evaluaciones/evidencias/resultados_2026-12-10.txt`.
Resumen:

| Prueba | Antes (auditoría) | Ahora |
|---|---|---|
| D-01 spam formulario | sin límite | **429** tras el límite por IP |
| D-02 mass assignment | aceptaba campos internos | ignorados; nace PENDING |
| D-03 PII / enumeración | — | sin endpoint público de clientes; respuesta neutra |
| D-05 doble reserva (API) | sobreventa | **409** |
| D-06 inyección SQL | — | 200/400, sin 500 ni traza (JPA parametrizado) |
| D-08 validación datos | sin `@Valid` | **400** en precio/año/fechas |
| D-12 cabeceras | ninguna | nosniff, DENY, Referrer-Policy, CSP |
| D-13 CHECK del DDL | pasa | pasa |
| D-14 precio/año inválidos | se insertaba | **rechazado** |
| D-15 solapamiento (BD) | dos filas | **rechazado** (EXCLUDE) |
| D-16 borrado físico | se borraba | **bloqueado** (trigger) |

## 4.1 Rendimiento (RNF03, prueba D-10)

Medición de carga con datos de volumen (306 vehículos, 3.007 reservas) y concurrencia 10/50/100
(300 peticiones por escenario). Evidencia completa en
`evaluaciones/evidencias/rendimiento_rnf03_2026-12-10.txt`.

| Endpoint | p95 @ c=100 | Veredicto |
|---|---|---|
| `GET /api/vehicles` (306 filas) | 11 ms | ✅ < 2 s |
| `GET /api/reservations` (3.007 filas) | 414 ms (max 745 ms) | ✅ < 2 s |
| `GET /api/public/available-vehicles` | 5 ms | ✅ < 2 s |

**RNF03 cumplido** (p95 < 2 s en todos los escenarios, sin errores 5xx). Recomendación: paginar
`GET /api/reservations` (`Pageable`) para que se mantenga plano al crecer el historial.

## 5. Cómo correrlas

```bash
mvn test                              # unitarias
bash evaluaciones/pruebas/defensivas.sh   # defensivas (requiere la app levantada en :8080)
```

> La prueba de carga (RNF03) se corrió con `curl` + `xargs -P` sobre datos de volumen; el detalle
> está en `evaluaciones/evidencias/rendimiento_rnf03_2026-12-10.txt`.
