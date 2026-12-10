# Fase 6 — Contrato de la API

> Documento de contrato pedido por la auditoría (hallazgos ARC-04, DOC-03). Todas las rutas
> devuelven JSON. Los errores siguen el formato `ApiError` (ver sección final).

Base URL local: `http://localhost:8080`

## Vehículos — `/api/vehicles`

| Método | Ruta | Body | Éxito | Errores |
|---|---|---|---|---|
| GET | `/api/vehicles` | — | 200 `[VehicleResponse]` (oculta RETIRED) | — |
| GET | `/api/vehicles/{id}` | — | 200 `VehicleResponse` | 404 |
| POST | `/api/vehicles` | `VehicleRequest` | 201 `VehicleResponse` | 400, 409 (patente duplicada) |
| PUT | `/api/vehicles/{id}` | `VehicleRequest` | 200 `VehicleResponse` | 400, 404, 409 (retirado) |
| PATCH | `/api/vehicles/{id}/deactivate` | — | 200 `VehicleResponse` | 400, 404, 409 (RF46: tiene reservas/alquiler) |
| PATCH | `/api/vehicles/{id}/reactivate` | — | 200 `VehicleResponse` | 400, 404 |

`VehicleRequest`: `{ licensePlate, brand, model, year (1950–2100), type, pricePerDay (>0) }`
`VehicleResponse`: `{ id, licensePlate, brand, model, year, type, status, pricePerDay, deactivatedAt }`

## Clientes — `/api/customers`

| Método | Ruta | Body | Éxito | Errores |
|---|---|---|---|---|
| GET | `/api/customers` | — | 200 `[CustomerResponse]` (sólo activos) | — |
| GET | `/api/customers/{id}` | — | 200 `CustomerResponse` | 404 |
| POST | `/api/customers` | `CustomerRequest` | 201 `CustomerResponse` | 400, 409 (documento duplicado) |
| PUT | `/api/customers/{id}` | `CustomerRequest` | 200 `CustomerResponse` | 400, 404, 409 |
| PATCH | `/api/customers/{id}/deactivate` | — | 200 `CustomerResponse` | 400, 404, 409 (tiene reservas/alquiler) |
| PATCH | `/api/customers/{id}/reactivate` | — | 200 `CustomerResponse` | 400, 404 |

`CustomerRequest`: `{ firstName, lastName, documentNumber (sólo dígitos), email, phone }`
`CustomerResponse`: `{ id, firstName, lastName, documentNumber, email, phone, active }`

## Reservas — `/api/reservations`

| Método | Ruta | Body | Éxito | Errores |
|---|---|---|---|---|
| GET | `/api/reservations` | — | 200 `[ReservationResponse]` | — |
| GET | `/api/reservations/{id}` | — | 200 `ReservationResponse` | 404 |
| POST | `/api/reservations` | `ReservationRequest` | 201 `ReservationResponse` | 400 (fechas/pasado), 404, 409 (solapamiento RN12) |
| PATCH | `/api/reservations/{id}/confirm` | — | 200 `ReservationResponse` | 400 (no PENDING), 404 |
| PATCH | `/api/reservations/{id}/cancel` | — | 200 `ReservationResponse` | 400, 404, 409 (ya tiene alquiler) |

`ReservationRequest`: `{ vehicleId, customerId, startDate (hoy o futuro), endDate (> startDate) }`
`ReservationResponse`: `{ id, vehicleId, vehicleLabel, customerId, customerName, startDate, endDate, status }`

## Alquileres — `/api/rentals`

| Método | Ruta | Body | Éxito | Errores |
|---|---|---|---|---|
| GET | `/api/rentals` | — | 200 `[RentalResponse]` | — |
| GET | `/api/rentals/{id}` | — | 200 `RentalResponse` | 404 |
| POST | `/api/rentals?confirmed=false` | `RentalRequest` | 201 `RentalResponse` | 400, 404, 409 (no disponible / reserva próxima de otro; reenviar `confirmed=true`) |
| POST | `/api/rentals/from-reservation/{reservationId}` | — | 201 `RentalResponse` | 400 (reserva cancelada), 404, 409 (ya tiene alquiler) |
| PATCH | `/api/rentals/{id}/finish` | — | 200 `RentalResponse` (calcula monto RN13) | 400 (no ACTIVE), 404 |
| PATCH | `/api/rentals/{id}/void` | — | 200 `RentalResponse` (sin monto, RN18) | 400, 404 |

`RentalRequest`: `{ vehicleId, customerId }`
`RentalResponse`: `{ id, vehicleId, vehicleLabel, customerId, customerName, reservationId, actualStartDate, actualEndDate, status, totalAmount }`

## Público — `/api/public` (sin login, con rate limit por IP)

| Método | Ruta | Body/Query | Éxito | Errores |
|---|---|---|---|---|
| GET | `/api/public/available-vehicles?startDate&endDate` | query ISO date | 200 `[AvailableVehicleResponse]` | 400, 429 (rate limit) |
| POST | `/api/public/reservations` | `PublicReservationRequest` | 201 `PublicReservationResponse` | 400, 404, 409, 429 |

`PublicReservationRequest`: `{ vehicleId, firstName, lastName, documentNumber, email, phone, startDate, endDate }`
`PublicReservationResponse` (neutro): `{ id, vehicleLabel, startDate, endDate, status }` — no expone
datos de otros clientes ni revela si el documento ya existía.

## Formato de error (`ApiError`)

```json
{
  "timestamp": "2026-12-10T00:53:40.995",
  "status": 404,
  "error": "Not Found",
  "message": "Vehicle not found: 99999",
  "path": "/api/vehicles/99999",
  "fields": null
}
```

En errores de validación (`400`), `fields` trae el detalle por campo:
`{ "year": "must be greater than or equal to 1950" }`.
