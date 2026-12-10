# Pruebas defensivas, *rate limiting*, DDoS controlado y validación de datos

## Grupo 3 — VeloRent · Sistema de Alquiler de Vehículos

**Ficha:** 3239137 — ADSO
**Fecha:** 9 de diciembre de 2026
**Ámbito:** exclusivamente local (`localhost` / `127.0.0.1`)
**Finalidad:** educativa y de mejora de la seguridad del propio equipo

---

## 0. Advertencia y reglas de juego

1. **Solo entorno local.** Todas las pruebas se ejecutan contra `localhost`: la API en `:8080` y PostgreSQL en `:5432` del equipo del grupo.
2. **Prohibido apuntar a producción**, a servicios de terceros, a la red del SENA o a cualquier host que no sea del propio equipo.
3. **No usar botnets, proxies públicos ni tráfico externo.** El "DDoS controlado" es una prueba de carga con concurrencia progresiva y duración limitada (máximo 60 s por escenario).
4. **No conservar datos reales.** Usar únicamente los datos de `docs/04-base-de-datos/sql/02-dml.sql` (Lucía Fernández, Valentina Ruiz, etc.) en una base de desarrollo desechable.
5. **No borrar la base de desarrollo** sin respaldo previo (`pg_dump`). Algunas pruebas **necesitan** escribir y luego limpiar.
6. **Registrar todo**: comando, hora, resultado, captura y conclusión. Un hallazgo sin evidencia no cuenta.
7. **Estado de partida**: en el commit `a21ca39` la Fase 6 solo tiene `RentalApplication` y 3 enums. **No existen endpoints todavía.** Las pruebas D-01 a D-12 quedan escritas y listas para ejecutarse en cuanto exista el primer controlador; las pruebas D-13 a D-16 **sí se pueden ejecutar hoy** contra PostgreSQL.

---

## 1. Entorno de prueba

| Elemento | Valor |
| --- | --- |
| Aplicación local | `http://localhost:8080` (`server.port=8080`) |
| Base de datos | PostgreSQL en `127.0.0.1:5432`, base `alquiler_vehiculos` |
| Usuario de la app | `postgres` (según `application.properties.example`) |
| Perfil | `dev` (por defecto, `ddl-auto=update`) |
| Datos | `docs/04-base-de-datos/sql/02-dml.sql` (5 vehículos, 4 clientes, reservas y alquileres de ejemplo) |
| Herramientas | `curl.exe`, PowerShell 7, `hey` o `k6`, OWASP ZAP (baseline), `psql`, JMeter (opcional), navegador con DevTools |

### Preparación

```powershell
# 1. Crear la base (una sola vez)
psql -h localhost -U postgres -c "CREATE DATABASE alquiler_vehiculos;"

# 2. Aplicar el esquema de la Fase 4 (hoy es la única forma: la app aún no genera tablas)
psql -h localhost -U postgres -d alquiler_vehiculos -f docs/04-base-de-datos/sql/01-ddl.sql
psql -h localhost -U postgres -d alquiler_vehiculos -f docs/04-base-de-datos/sql/02-dml.sql

# 3. Verificar el esquema
psql -h localhost -U postgres -d alquiler_vehiculos -c "\dt"
psql -h localhost -U postgres -d alquiler_vehiculos -c "SELECT count(*) FROM vehicles;"

# 4. Cuando exista el primer controlador, levantar la app
mvn spring-boot:run
```

> **Nota importante:** mientras la app use `spring.jpa.hibernate.ddl-auto=update`, Hibernate puede **recrear o alterar** tablas y perder los CHECK del DDL manual. Para las pruebas de base de datos (D-13 a D-16), aplicar el `01-ddl.sql` y **no arrancar la app** en el mismo esquema; usar una base aparte para la API (`alquiler_vehiculos_app`) o cambiar a `validate` + Flyway antes de mezclar.

---

## 2. Límites ya implementados (verificados en código)

| Control | Estado | Evidencia |
| --- | --- | --- |
| Autenticación | ❌ **No existe por diseño** | `CLAUDE.md` sección 7; RE03 |
| Autorización / roles | ❌ No existe | RE03 |
| Rate limiting del formulario público | ❌ No existe | Sin filtro ni dependencia |
| CAPTCHA | ❌ No existe | Sin dependencia |
| Validación de entrada | ⚠️ Prevista (`spring-boot-starter-validation` en `pom.xml`), **sin usar** | `pom.xml` |
| Límite de tamaño de request | ⚠️ Solo el de Tomcat por defecto (2 MB) | Sin configuración |
| Timeout de conexión a BD | ⚠️ Por defecto de HikariCP | Sin configuración |
| Cabeceras de seguridad | ❌ Ninguna | Sin Spring Security |
| CORS | ❌ No definido | Sin configuración |
| Borrado físico prohibido | ⚠️ **Solo por convención** (RN15); la BD lo permite | `01-ddl.sql` sin triggers ni permisos |
| No solapamiento de reservas (RN12) | ⚠️ **Solo previsto en el servicio**; la BD lo permite | `01-ddl.sql` sin `EXCLUDE` |

> Estos límites son la línea base. Las pruebas siguientes miden la distancia entre lo declarado y lo que realmente protege al sistema.

---

## 3. Catálogo de pruebas

### D-01 · Spam del formulario público de reserva

**Objetivo:** comprobar si el formulario público acepta reservas ilimitadas creadas por un script (sin CAPTCHA ni límite por IP).

**Endpoint previsto:** `POST /api/public/reservations` (RF43).

```powershell
1..50 | ForEach-Object {
  $body = @{
    firstName      = "Spam"
    lastName       = "Prueba$_"
    documentNumber = "99000$_"
    email          = "spam$_@correo.test"
    vehicleId      = 1
    startDate      = "2026-12-20"
    endDate        = "2026-12-22"
  } | ConvertTo-Json
  curl.exe -s -o NUL -w "intento $_ => %{http_code}`n" `
    -X POST http://localhost:8080/api/public/reservations `
    -H "Content-Type: application/json" -d $body
}
```

**Esperado (estado actual):** 50 respuestas `201 Created` y 50 clientes/reservas nuevos.
**Resultado probable:** **hallazgo SEC-03** — sin *rate limiting* ni verificación.
**Remediación:** límite por IP (Bucket4j/Resilience4j) + hCaptcha/Turnstile + límite por documento/día.
**Limpieza:** `DELETE FROM reservations WHERE customer_id IN (SELECT id FROM customers WHERE email LIKE 'spam%@correo.test');` y luego los clientes (solo en la base de pruebas).

---

### D-02 · *Mass assignment* en la creación de reservas

**Objetivo:** comprobar si el cliente puede fijar campos internos (`id`, `status`, `totalAmount`, `active`) porque se exponen las entidades sin DTOs.

```powershell
$body = @{
  id             = 9999
  status         = "CONFIRMED"
  customerId     = 1
  vehicleId      = 1
  startDate      = "2026-12-20"
  endDate        = "2026-12-22"
  totalAmount    = 1
} | ConvertTo-Json
curl.exe -i -X POST http://localhost:8080/api/reservations `
  -H "Content-Type: application/json" -d $body
```

**Esperado (diseño correcto):** `400 Bad Request` por campos no permitidos, o los campos ignorados.
**Resultado probable:** **hallazgo SEC-02** — si la entidad se deserializa directa, la reserva nace `CONFIRMED` y con monto manipulado.
**Remediación:** DTO de entrada con solo los campos públicos, o `@JsonProperty(access = READ_ONLY)` en `id`, `status`, `totalAmount`, `deactivatedAt`.

---

### D-03 · Enumeración y exposición de datos personales (PII)

**Objetivo:** comprobar si `GET /api/customers` devuelve documentos, emails y teléfonos de todos los clientes, y si se puede inferir si un documento existe.

```powershell
curl.exe -s http://localhost:8080/api/customers
curl.exe -s http://localhost:8080/api/customers/1
# Sondeo de documentos (en el formulario público)
1..5 | ForEach-Object {
  curl.exe -s -o NUL -w "doc 3011122$_ => %{http_code}`n" `
    "http://localhost:8080/api/public/customers/exists?documentNumber=3011122$_"
}
```

**Esperado:** el back-office **sí** devuelve PII (lo necesita el empleado), pero el formulario público **nunca** revela si el documento existe (decisión registrada en `05-mockups/00-asignacion.md` línea 190).
**Resultado probable:** **hallazgo SEC-02** si el endpoint público responde distinto para documento existente y no existente.
**Remediación:** respuesta neutral (`201` con la reserva creada en ambos casos), DTO de salida sin campos internos, y jamás un endpoint `exists` público.

---

### D-04 · IDOR (acceso a recursos ajenos)

**Objetivo:** comprobar si un cliente puede leer o cancelar la reserva de otro cambiando el `id`.

```powershell
curl.exe -s -o NUL -w "reserva 1 => %{http_code}`n" http://localhost:8080/api/reservations/1
curl.exe -s -o NUL -w "reserva 2 => %{http_code}`n" http://localhost:8080/api/reservations/2
curl.exe -s -o NUL -w "cancelar 2 => %{http_code}`n" -X PATCH http://localhost:8080/api/reservations/2/cancel
```

**Esperado en un MVP sin login:** todos los IDs son accesibles (el sistema no distingue usuarios).
**Resultado probable:** **hallazgo SEC-01** — aceptado para el MVP académico, inaceptable para uso real.
**Remediación:** si se agrega autenticación, token de reserva (`UUID` no adivinable enviado al cliente) para el flujo público y verificación de propiedad en el back-office.

---

### D-05 · Doble reserva concurrente (RN12)

**Objetivo:** comprobar si dos peticiones simultáneas para el mismo vehículo y rango de fechas crean **dos** reservas (sobreventa).

```powershell
# 20 peticiones simultáneas idénticas
$body = @{
  customerId = 1; vehicleId = 3
  startDate  = "2027-01-10"; endDate = "2027-01-15"
} | ConvertTo-Json
1..20 | ForEach-Object -Parallel {
  curl.exe -s -o NUL -w "%{http_code}`n" -X POST http://localhost:8080/api/reservations `
    -H "Content-Type: application/json" -d $using:body
} -ThrottleLimit 20

psql -h localhost -U postgres -d alquiler_vehiculos -c `
  "SELECT count(*) FROM reservations WHERE vehicle_id=3 AND start_date='2027-01-10' AND end_date='2027-01-15';"
```

**Esperado:** 1 respuesta `201` y 19 `409 Conflict`; en BD **1 fila**.
**Resultado probable:** **hallazgo DBA-01 / API-05** — varias filas si el servicio no usa transacción con bloqueo.
**Remediación:** `@Transactional` + `SELECT ... FOR UPDATE` sobre el vehículo, o `EXCLUDE USING gist` en PostgreSQL (ver D-15).

---

### D-06 · Inyección SQL en filtros y búsquedas

**Objetivo:** comprobar que los filtros usan consultas parametrizadas (JPA/`@Query` con parámetros).

```powershell
curl.exe -s -o NUL -w "inyeccion 1 => %{http_code}`n" `
  "http://localhost:8080/api/customers?lastName=Fernandez%27%20OR%20%271%27%3D%271"
curl.exe -s -o NUL -w "inyeccion 2 => %{http_code}`n" `
  "http://localhost:8080/api/vehicles?status=AVAILABLE%27%3B%20DROP%20TABLE%20vehicles%3B--"
curl.exe -s -o NUL -w "inyeccion 3 => %{http_code}`n" `
  "http://localhost:8080/api/reservations?from=2026-01-01%27%20UNION%20SELECT%20null,null,null--"
```

**Esperado:** `400`/`200` con resultado vacío, nunca `500` con traza SQL ni tablas borradas.
**Resultado probable:** sin riesgo si se usa Spring Data JPA; **riesgo alto** si aparece `@Query(nativeQuery = true)` concatenado.
**Remediación:** solo consultas derivadas o `@Query` con `:param`; nunca concatenar strings.

---

### D-07 · XSS en el formulario público

**Objetivo:** comprobar si los datos del cliente se reflejan sin escapar en la UI o en las respuestas JSON consumidas por el prototipo.

```powershell
$body = @{
  firstName = "<img src=x onerror=alert(1)>"
  lastName  = "<script>alert('xss')</script>"
  documentNumber = "88888888"
  email = "xss@correo.test"
  vehicleId = 1; startDate = "2027-02-01"; endDate = "2027-02-03"
} | ConvertTo-Json
curl.exe -s -X POST http://localhost:8080/api/public/reservations `
  -H "Content-Type: application/json" -d $body

curl.exe -s http://localhost:8080/api/customers | Select-String "script|onerror"
```

**Esperado:** el JSON conserva el texto tal cual (correcto), pero la UI que lo muestre debe **escaparlo**.
**Resultado probable:** riesgo si la UI se construye con `innerHTML`.
**Remediación:** `textContent` en JS, escape automático de plantillas, `Content-Security-Policy` restrictiva.

---

### D-08 · Manipulación de fechas y montos

**Objetivo:** comprobar las validaciones de RN05/RN13 (días efectivos, tolerancia) y del monto calculado.

```powershell
# fin anterior al inicio
curl.exe -s -o NUL -w "invertido => %{http_code}`n" -X POST http://localhost:8080/api/reservations `
  -H "Content-Type: application/json" `
  -d '{"customerId":1,"vehicleId":1,"startDate":"2027-03-10","endDate":"2027-03-05"}'

# fecha en el pasado
curl.exe -s -o NUL -w "pasado => %{http_code}`n" -X POST http://localhost:8080/api/reservations `
  -H "Content-Type: application/json" `
  -d '{"customerId":1,"vehicleId":1,"startDate":"2020-01-01","endDate":"2020-01-05"}'

# monto negativo o precio cero
curl.exe -s -o NUL -w "precio 0 => %{http_code}`n" -X POST http://localhost:8080/api/vehicles `
  -H "Content-Type: application/json" `
  -d '{"licensePlate":"ZZ999ZZ","brand":"Test","model":"X","year":2020,"type":"Económico","pricePerDay":-5}'
```

**Esperado:** `400` en los tres casos; el monto del alquiler se calcula en el servicio, no lo envía el cliente.
**Resultado probable:** **hallazgo API-02** — sin `@Valid`, sin `@Positive`, sin `@Future`.
**Remediación:** `@NotNull`, `@FutureOrPresent`, `@Positive`, `@DecimalMin("0.01")` y validación cruzada de fechas en el servicio.

---

### D-09 · Reactivación y borrado lógico (RN15–RN18)

**Objetivo:** comprobar que dar de baja/reactivar funciona y que **nada** se borra físicamente.

```powershell
# baja de cliente
curl.exe -s -o NUL -w "baja cliente => %{http_code}`n" -X PATCH http://localhost:8080/api/customers/2/deactivate
# reactivación
curl.exe -s -o NUL -w "reactivar => %{http_code}`n" -X PATCH http://localhost:8080/api/customers/2/reactivate
# baja de vehículo con reserva pendiente: debe fallar (RF46)
curl.exe -s -o NUL -w "baja vehiculo con reserva => %{http_code}`n" -X PATCH http://localhost:8080/api/vehicles/3/deactivate

psql -h localhost -U postgres -d alquiler_vehiculos -c `
  "SELECT id, first_name, active, deactivated_at FROM customers WHERE id=2;"
```

**Esperado:** `active=false` + `deactivated_at` al dar de baja; ambos vuelven a `true`/`NULL` al reactivar; `409` al intentar dar de baja un vehículo con reservas PENDIENTE/CONFIRMADA.
**Resultado probable:** correcto solo si el servicio implementa RN15–RN17; la BD por sí sola **no impide** el `DELETE` físico (ver D-16).
**Remediación:** validar en servicio + `REVOKE DELETE` al usuario de la app + trigger de bloqueo.

---

### D-10 · Carga progresiva (RNF03 < 2 s)

**Objetivo:** medir el tiempo de respuesta on los listados y la búsqueda de disponibilidad bajo carga creciente.

```powershell
# hey: 10, 50 y 100 conexiones durante 30 s
hey -z 30s -c 10  http://localhost:8080/api/vehicles
hey -z 30s -c 50  http://localhost:8080/api/vehicles
hey -z 30s -c 100 "http://localhost:8080/api/public/availability?startDate=2027-04-01&endDate=2027-04-05"
```

**Esperado (RNF03):** p95 < 2 s en los tres escenarios, sin errores 5xx.
**Resultado probable:** depende de si los índices del DDL se respetan; `idx_reservations_vehicle_dates` es clave para la disponibilidad.
**Remediación:** `spring.jpa.open-in-view=false`, paginación obligatoria (`Pageable`), `EXPLAIN ANALYZE` de la consulta de solapamiento.

---

### D-11 · DDoS controlado (agotamiento de conexiones)

**Objetivo:** verificar que la app se recupera tras una ráfaga corta, y si el pool de conexiones se agota.

```powershell
# Ráfaga de 60 s con 200 conexiones: suficiente para saturar Tomcat/Hikari, no es un ataque real
hey -z 60s -c 200 http://localhost:8080/api/vehicles | Out-File evidencia-d11.txt

# Inmediatamente después, comprobar recuperación
curl.exe -s -o NUL -w "recuperacion => %{http_code} en %{time_total}s`n" http://localhost:8080/api/vehicles
```

**Esperado:** errores 503/timeout durante la ráfaga; recuperación total en menos de 30 s al terminar.
**Resultado probable:** **hallazgo SEC-06/SEC-08** — sin límite de conexiones ni *timeouts* configurados.
**Remediación:** `server.tomcat.threads.max`, `server.tomcat.accept-count`, Hikari `maximum-pool-size`, `connection-timeout`, y *rate limiting* en el borde (Nginx/API Gateway).

---

### D-12 · Cabeceras de seguridad y CORS

**Objetivo:** comprobar el endurecimiento HTTP.

```powershell
curl.exe -s -D - -o NUL http://localhost:8080/api/vehicles
curl.exe -s -D - -o NUL -H "Origin: http://evil.test" http://localhost:8080/api/vehicles
```

**Esperado:** `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Content-Security-Policy`, `Referrer-Policy`, y CORS que **no** refleje `*` con credenciales.
**Resultado probable:** **hallazgo SEC-06** — sin Spring Security no hay cabeceras.
**Remediación:** `spring-boot-starter-security` + `HttpSecurity.headers(...)` + `CorsConfigurationSource` con orígenes explícitos.

---

### D-13 · Validación de datos a nivel de base (ejecutable hoy)

**Objetivo:** comprobar que los CHECK del DDL rechazan datos inválidos aunque la API no valide.

```powershell
# fechas invertidas
psql -h localhost -U postgres -d alquiler_vehiculos -c `
  "INSERT INTO reservations(vehicle_id,customer_id,start_date,end_date) VALUES (1,1,'2027-05-10','2027-05-01');"

# estado inválido
psql -h localhost -U postgres -d alquiler_vehiculos -c `
  "INSERT INTO vehicles(license_plate,brand,model,year,type,status,price_per_day) VALUES ('QQ111QQ','X','Y',2020,'Económico','ROTO',100);"

# vehículo RETIRED sin fecha de baja
psql -h localhost -U postgres -d alquiler_vehiculos -c `
  "UPDATE vehicles SET status='RETIRED' WHERE id=1;"

# alquiler VOIDED con monto
psql -h localhost -U postgres -d alquiler_vehiculos -c `
  "UPDATE rentals SET status='VOIDED' WHERE id=1;"
```

**Esperado:** las cuatro operaciones fallan con `violates check constraint`.
**Resultado:** ✅ si el `01-ddl.sql` está aplicado tal cual; documentar el mensaje exacto de cada una como evidencia.

---

### D-14 · Precio y año sin restricción (hallazgo esperado)

**Objetivo:** demostrar que el DDL acepta precios negativos y años imposibles.

```powershell
psql -h localhost -U postgres -d alquiler_vehiculos -c `
  "INSERT INTO vehicles(license_plate,brand,model,year,type,price_per_day) VALUES ('RR222RR','X','Y',1800,'Económico',-500);"
psql -h localhost -U postgres -d alquiler_vehiculos -c `
  "SELECT license_plate, year, price_per_day FROM vehicles WHERE license_plate='RR222RR';"
```

**Esperado (estado actual):** inserción exitosa.
**Resultado:** **hallazgo DBA-05** — falta `CHECK (price_per_day > 0)` y `CHECK (year BETWEEN 1950 AND 2100)`.
**Remediación:** agregar ambas restricciones al DDL y a las anotaciones de la entidad.

---

### D-15 · Doble reserva a nivel de base (ejecutable hoy)

**Objetivo:** demostrar que la BD permite rangos solapados para el mismo vehículo (RN12 desprotegida).

```powershell
psql -h localhost -U postgres -d alquiler_vehiculos -c `
  "INSERT INTO reservations(vehicle_id,customer_id,start_date,end_date,status) VALUES (1,1,'2027-06-01','2027-06-10','CONFIRMED');"
psql -h localhost -U postgres -d alquiler_vehiculos -c `
  "INSERT INTO reservations(vehicle_id,customer_id,start_date,end_date,status) VALUES (1,2,'2027-06-05','2027-06-12','CONFIRMED');"
psql -h localhost -U postgres -d alquiler_vehiculos -c `
  "SELECT id, start_date, end_date, status FROM reservations WHERE vehicle_id=1 ORDER BY start_date;"
```

**Esperado (estado actual):** **dos filas** solapadas → sobreventa posible si el servicio falla.
**Resultado:** **hallazgo DBA-01**.
**Remediación (PostgreSQL):**

```sql
CREATE EXTENSION IF NOT EXISTS btree_gist;
ALTER TABLE reservations ADD CONSTRAINT no_overlap
  EXCLUDE USING gist (
    vehicle_id WITH =,
    daterange(start_date, end_date, '[]') WITH &&
  ) WHERE (status <> 'CANCELLED');
```

Tras aplicarla, repetir D-15: la segunda inserción debe fallar con `conflicting key value violates exclusion constraint`.

---

### D-16 · Borrado físico de datos (ejecutable hoy)

**Objetivo:** comprobar si un `DELETE` destruye el historial que RN15 dice conservar.

```powershell
psql -h localhost -U postgres -d alquiler_vehiculos -c `
  "DELETE FROM reservations WHERE id = (SELECT min(id) FROM reservations) RETURNING id;"
psql -h localhost -U postgres -d alquiler_vehiculos -c "SELECT count(*) FROM reservations;"
```

**Esperado (estado actual):** el `DELETE` se ejecuta y el historial desaparece.
**Resultado:** **hallazgo DBA-06** — la regla de negocio no está protegida por la base.
**Remediación:** `REVOKE DELETE ON vehicles, customers, reservations, rentals FROM app_user;` + trigger `BEFORE DELETE ... RAISE EXCEPTION`.

---

## 4. Matriz de resultados

| Prueba | Qué mide | Estado hoy | Resultado esperado | Hallazgo |
| --- | --- | --- | --- | --- |
| D-01 | Spam del formulario público | No ejecutable (sin endpoint) | Sin límite | SEC-03 |
| D-02 | *Mass assignment* | No ejecutable | Campos internos aceptados | SEC-02 |
| D-03 | PII y enumeración | No ejecutable | PII expuesta en back-office | SEC-02 |
| D-04 | IDOR | No ejecutable | Todo accesible sin login | SEC-01 |
| D-05 | Doble reserva concurrente | No ejecutable | Sobreventa posible | DBA-01 / API-05 |
| D-06 | Inyección SQL | No ejecutable | Sin riesgo con JPA | — |
| D-07 | XSS | No ejecutable | Riesgo si UI usa `innerHTML` | SEC-06 |
| D-08 | Fechas y montos | No ejecutable | Sin validación aún | API-02 |
| D-09 | Borrado lógico | No ejecutable | A depender del servicio | API-04 |
| D-10 | Carga 10/50/100 | No ejecutable | Sin medición | RNF03 |
| D-11 | Ráfaga 200 conexiones | No ejecutable | Sin límites | SEC-06 |
| D-12 | Cabeceras y CORS | No ejecutable | Sin cabeceras | SEC-06 |
| D-13 | CHECK del DDL | ✅ **Ejecutable** | 4 rechazos correctos | — |
| D-14 | Precio/año inválidos | ✅ **Ejecutable** | Inserción aceptada | DBA-05 |
| D-15 | Doble reserva en BD | ✅ **Ejecutable** | Dos filas solapadas | DBA-01 |
| D-16 | Borrado físico | ✅ **Ejecutable** | `DELETE` exitoso | DBA-06 |

**Resultado global esperado:** 4 de 16 pruebas se pueden ejecutar hoy; 12 quedan bloqueadas por la ausencia de endpoints. De las ejecutables, **1 pasa** (D-13) y **3 fallan** (D-14, D-15, D-16), lo que confirma que la base de datos por sí sola no protege las reglas de negocio RN12 ni RN15.

---

## 5. Plan de remediación priorizado

| Prioridad | Acción | Prueba que la valida |
| --- | --- | --- |
| **P0** | Implementar el primer vertical (Vehículos) con `@Valid` y DTO de escritura | D-02, D-08 |
| **P0** | Transacción + bloqueo en reservas, o `EXCLUDE` en PostgreSQL | D-05, D-15 |
| **P0** | `REVOKE DELETE` y trigger de bloqueo | D-16 |
| **P1** | Rate limit por IP + CAPTCHA en el formulario público | D-01 |
| **P1** | DTOs de salida / `@JsonIgnore` en entidades | D-03 |
| **P1** | `CHECK (price_per_day > 0)` y `CHECK (year BETWEEN 1950 AND 2100)` | D-14 |
| **P2** | Spring Security: cabeceras + CORS explícito | D-12 |
| **P2** | Límites de Tomcat/Hikari + timeouts | D-10, D-11 |
| **P2** | Escapado en UI y CSP | D-07 |
| **P3** | Token de reserva no adivinable para el flujo público | D-04 |

---

## 6. Evidencias a conservar

Por cada prueba ejecutada:

1. **Comando** exacto (PowerShell o `psql`).
2. **Salida** completa (`Out-File` o captura de terminal).
3. **Consulta de verificación** en la BD (cuando aplique).
4. **Conclusión**: pasa / falla + hallazgo asociado.
5. **Fecha y hora**.

Guardar en `evaluaciones/evidencias/` con el nombre `D-NN_<fecha>.txt`. Sin evidencia, la prueba se considera no realizada.

---

## 7. Nota ética y de alcance

- Todas las pruebas se ejecutan **solo en local**, contra una base de datos de desarrollo desechable y los datos de ejemplo del propio proyecto.
- El "DDoS controlado" es una prueba de carga de **60 segundos como máximo** con `hey`; no se usan botnets, reflexión, amplificación ni tráfico de terceros.
- No se ataca infraestructura del SENA, de GitHub ni de ningún proveedor.
- El objetivo es **endurecer el propio sistema**: cada hallazgo se convierte en una tarea del backlog con su prueba de regresión.
- Este documento se entrega al grupo como plan ejecutable; **no se ejecutaron** D-01 a D-12 en esta auditoría porque la Fase 6 todavía no tiene endpoints.

---

*Documento generado el 9 de diciembre de 2026 para la ficha 3239137 — ADSO. Grupo 7 excluido por cancelación del proyecto.*
