# Fase 6 — Programa funcional (MVP): cómo arrancar y división del trabajo

Última fase del trabajo integrador: pasar de la documentación y el prototipo a un **MVP funcional**.
Según el stack elegido (ver `CLAUDE.md`, sección 4): **Spring Boot 3 + Java 17 + PostgreSQL**, una
**API REST** para el back-office del empleado y una **UI mínima** para el formulario público de
reserva del cliente (la única pantalla que el MVP exige programar).

- **Nivel**: junior. Se prioriza simplicidad y legibilidad sobre patrones avanzados (ver `CLAUDE.md`).
- **Idioma del código**: **inglés** (clases, variables, métodos, comentarios). Ver la tabla de
  equivalencias español→inglés en `CLAUDE.md`, sección 6.
- **Sin**: autenticación/login, DTOs, Lombok, migraciones Flyway. Se exponen las entidades como JSON
  y se usa `ddl-auto=update` (deuda técnica aceptada, `CLAUDE.md` sección 7).

---

## 0. Cómo arrancar la Fase 6 (setup técnico)

Este arranque lo hace **la parte principal (chaarlyez) primero**, porque las partes suplementarias
necesitan que el proyecto ya levante y tenga la estructura base. Pasos:

1. **Renombrar el paquete a inglés**: `com.alquilervehiculos` → **`com.vehiclerental`** (nombre
   propuesto; confirmar en el equipo). Mover `controller/`, `service/`, `repository/`, `model/`.
2. **Clase main**: crear `RentalApplication.java` con `@SpringBootApplication` en la raíz del paquete.
3. **Configuración**: copiar `src/main/resources/application.properties.example` →
   `application.properties` y completar con las credenciales reales de PostgreSQL. Crear la base de
   datos local (`alquiler_vehiculos`). `application.properties` **no se commitea** si tiene
   credenciales (ya está en `.gitignore`).
4. **Levantar y verificar**: `mvn spring-boot:run`. Que arranque, conecte a la BD y que Hibernate
   (`ddl-auto=update`) genere las tablas a partir de las entidades.
5. **Enums de estado compartidos**: definir los enums en inglés (`VehicleStatus`, `ReservationStatus`,
   `RentalStatus`) para que las 3 partes usen los mismos valores (`AVAILABLE`, `PENDING`, etc.).
6. **Datos de ejemplo**: cargar la flota y los clientes de demostración (adaptar `02-dml.sql` de la
   Fase 4 a los nombres en inglés, o un pequeño seeder) para poder probar los flujos.

> Cuando el proyecto levanta, conecta a la BD y crea las tablas vacías, el arranque está listo y las
> 3 partes pueden trabajar en paralelo.

---

## 1. División en 3 partes (una principal + dos suplementarias)

Misma mecánica que las Fases 3, 4 y 5 (3 partes, una por integrante), pero esta vez **no es un
reparto parejo**: hay una **parte principal** (el núcleo del sistema) y dos **suplementarias**
(módulos CRUD de apoyo que el núcleo usa).

| Parte | Integrante | Rol | Alcance |
|---|---|---|---|
| **Principal** | **chaarlyez** | Núcleo del sistema + integración | Arranque técnico (sección 0), **dominio central: Reservas (`Reservation`) + Alquileres (`Rental`)** con todas sus reglas de negocio, **formulario público de reserva** (la única UI), manejo de errores compartido e **integración final** de las 3 partes. |
| Suplementaria 1 | Johann-Tafur | Módulo Vehículos | CRUD de `Vehicle`: entidad, repository, service y controller. Estados, mantenimiento y borrado lógico (`RETIRED`). |
| Suplementaria 2 | mariocardona970546 | Módulo Clientes | CRUD de `Customer`: entidad, repository, service y controller. Activo/reactivación y borrado lógico (`active = false`). |

**Por qué este reparto**: Reservas y Alquileres son el corazón del negocio (ahí viven las reglas de
disponibilidad, solapamiento, cálculo de días y el ciclo de vida del alquiler), y además **dependen**
de Vehículos y Clientes. Por eso la parte principal toma el núcleo + la integración, y las
suplementarias son dos módulos CRUD autocontenidos que el núcleo referencia.

> **Nota**: este reparto cambia respecto a las fases anteriores (antes Johann hacía Vehículos +
> Clientes, y mario hacía Alquileres). Acá Clientes pasa a mario y Reservas+Alquileres al núcleo
> (chaarlyez). Si al equipo le conviene intercambiar las dos suplementarias (Johann↔mario), se puede
> hacer sin afectar la estructura.

---

## 2. Qué entrega cada parte

### Parte principal — chaarlyez (núcleo + integración)
- Arranque técnico completo (sección 0): paquete en inglés, clase main, config, enums, datos de ejemplo.
- Entidad `Reservation` (FK a `Customer` y `Vehicle`) + repository + service + `ReservationController`:
  - `GET /api/reservations`, `GET /api/reservations/{id}`, `POST /api/reservations`,
    confirmar y cancelar reserva.
- Entidad `Rental` (FK opcional a `Reservation`, FK a `Customer` y `Vehicle`) + repository + service +
  `RentalController`:
  - `GET /api/rentals`, `GET /api/rentals/{id}`, iniciar alquiler (desde reserva o directo),
    finalizar y anular, con el cálculo de `totalAmount`.
- **Reglas de negocio centrales** (ver sección 3).
- **Formulario público de reserva** (épica E5): UI mínima + endpoint público que crea/reactiva el
  cliente y la reserva en una sola transacción.
- Manejo de errores compartido (un `@ControllerAdvice` simple) e **integración final**: que los 3
  módulos funcionen juntos, más una prueba de humo del flujo completo (reserva → alquiler → fin).

### Suplementaria 1 — Johann-Tafur (Vehículos)
- Entidad `Vehicle` (`licensePlate`, `brand`, `model`, `year`, `type`, `status`, `pricePerDay`,
  `deactivatedAt`), con validaciones Bean Validation y `UNIQUE` en `licensePlate`.
- `VehicleRepository`, `VehicleService`, `VehicleController`:
  - `GET /api/vehicles` (con filtro por estado, incluido `RETIRED`), `GET /api/vehicles/{id}`,
    `POST /api/vehicles`, `PUT /api/vehicles/{id}`.
  - Marcar/desmarcar mantenimiento y **dar de baja lógicamente** (`RETIRED`, sin `DELETE` físico).

### Suplementaria 2 — mariocardona970546 (Clientes)
- Entidad `Customer` (`firstName`, `lastName`, `documentNumber`, `email`, `phone`, `active`,
  `deactivatedAt`), con validaciones y `UNIQUE` en `documentNumber`.
- `CustomerRepository`, `CustomerService`, `CustomerController`:
  - `GET /api/customers` (oculta los inactivos por defecto), `GET /api/customers/{id}`,
    `POST /api/customers`, `PUT /api/customers/{id}`.
  - **Dar de baja** (`active = false`) y **reactivar**, sin `DELETE` físico.

---

## 3. Reglas de negocio a resolver al arrancar (decisiones 4-12)

Antes de programar el núcleo, la parte principal define las **decisiones 4 a 12** que quedaron
acordadas para resolver en la Fase 6 (ver `docs/05-mockups/04-revision-integracion.md`, sección 4).
La mayoría cae sobre Reservas/Alquileres:

- **Disponibilidad y solapamiento (RN12)**: una reserva no puede pisar otra del mismo vehículo.
- **Decisión 4**: alquiler de un vehículo con reserva de otro cliente → advertencia + confirmación.
- **Decisión 5**: no se alquila un vehículo que no esté `AVAILABLE`.
- **Decisión 7**: toda devolución factura mínimo un día.
- **Decisión 8**: la fecha real de retiro es la que se factura.
- **Decisión 9**: rechazar reservas con inicio anterior a hoy.
- **Decisión 10**: reservas pendientes vencidas las cancela el empleado a mano.
- **Decisión 11**: documento solo con dígitos (lo valida la suplementaria de Clientes).
- **Decisión 12**: en la reserva pública, crear/reactivar cliente y guardar la reserva en una sola
  transacción.
- **Decisión 6** (Vehículos): no se permite reservar un vehículo en mantenimiento en el MVP.

---

## 4. Organización del equipo

Igual que en las fases anteriores: cada integrante trabaja en su rama y abre PR a `main`.

- Ramas: `chaarlyez-fase6-nucleo`, `johann-tafur-fase6-vehiculos`, `mariocardona970546-fase6-clientes`.
- **Orden sugerido**:
  1. La parte principal hace primero el **arranque técnico** (sección 0) y lo mergea a `main`, para
     que las suplementarias partan de un proyecto que ya levanta.
  2. Las dos suplementarias desarrollan sus módulos CRUD **en paralelo** (son independientes entre sí).
  3. La parte principal integra Reservas y Alquileres, que **referencian** `Vehicle` y `Customer`, y
     cierra con la prueba de humo del flujo completo.
- Cada PR se revisa con `/code-review` (feature chica) antes de mergear, como sugiere `CLAUDE.md`
  (sección 8).

---

## 5. Checklist de arranque

- [ ] Paquete renombrado a inglés y clase main creada; el proyecto levanta con `mvn spring-boot:run`.
- [ ] Conexión a PostgreSQL ok; Hibernate genera las tablas vacías.
- [ ] Enums de estado en inglés definidos y acordados por los 3.
- [ ] Datos de ejemplo cargados (flota + clientes de demostración).
- [ ] Decisiones 4-12 resueltas y anotadas.
- [ ] Las 3 ramas creadas y el reparto confirmado por el equipo.
