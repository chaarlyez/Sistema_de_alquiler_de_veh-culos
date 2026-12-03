# Roadmap del trabajo integrador — Sistema de Alquiler de Vehículos

Este documento trackea el avance de las 6 fases definidas para el trabajo integrador. Se actualiza
al cerrar cada fase.

| # | Fase | Actividades principales | Entregable | Estado |
|---|---|---|---|---|
| 1 | Épica y Stories | Definir problema, objetivo, usuarios y funcionalidades principales. Crear épicas y dividirlas en historias de usuario. | Épicas + Historias de usuario | ✅ Cerrada |
| 2 | Requerimientos | Identificar y documentar requerimientos funcionales y no funcionales. Definir reglas de negocio y criterios de aceptación. | Documento de requerimientos | ✅ Cerrada |
| 3 | Diagramas UML | Modelar el sistema a partir de los requerimientos. Casos de uso, clases, secuencia, actividades. | Diagramas UML | ✅ Cerrada |
| 4 | Base de datos | Identificar entidades, atributos y relaciones. Modelo conceptual, lógico y físico. Script SQL. | Modelo ER/UML + Script de BD | ✅ Cerrada |
| 5 | Mockup / Prototipo | Diseñar interfaces principales y flujo de navegación. Validar experiencia antes de programar. | Mockup/prototipo navegable | ✅ Cerrada |
| 6 | Programa funcional | Seleccionar tecnologías, desarrollar funcionalidades prioritarias, integrar frontend, backend y BD, pruebas. | MVP funcional | ⬜ Pendiente |

## Decisiones que aplican a todas las fases

- **Idioma de la documentación**: español (fases 1 a 5).
- **Idioma del código**: inglés — nombres de clases/variables/métodos y comentarios (fase 6). El
  scaffolding creado en la sesión de setup técnico (paquete `com.alquilervehiculos`) usa nombres en
  español y se va a renombrar a inglés recién al llegar a la Fase 6, para no duplicar trabajo.
- **Nivel**: junior — documentos y modelos simples, sin sobre-ingeniería. Ver `CLAUDE.md` para las
  convenciones generales del proyecto.

## Ubicación de entregables

```
docs/
├── 00-roadmap.md                      (este archivo)
├── 01-epicas-historias-usuario.md     (Fase 1)
├── 02-requerimientos.md               (Fase 2)
├── cambios/                           (cambios posteriores al cierre de una fase)
│   └── 01-borrado-logico.md           (borrado lógico — afecta Fases 1-4, validado y cerrado)
├── 03-uml/                            (Fase 3 - cerrada)
│   ├── 00-asignacion.md               (división del trabajo en 3 partes)
│   ├── 01-johann-tafur-vehiculos-clientes.md
│   ├── 02-reservas-chaarlyez.md
│   ├── 03-alquileres-mariocardona970546.md
│   ├── 04-revision-integracion.md     (revisión de coherencia entre las 3 partes)
│   └── fuentes/                       (fuentes editables .mmd de los 23 diagramas UML)
├── 04-base-de-datos/                  (Fase 4 - cerrada)
│   ├── 00-asignacion.md               (división del trabajo en 3 partes)
│   ├── 01-johann-tafur-vehiculos-clientes.md
│   ├── 02-reservas-chaarlyez.md
│   ├── 03-alquileres-mariocardona970546.md
│   └── 04-revision-integracion.md     (revisión de coherencia entre las 3 partes)
└── 05-mockups/                        (Fase 5 - en curso)
    ├── 00-asignacion.md               (división del trabajo en 3 partes)
    ├── fuentes/                       (fuentes .mmd de los diagramas de navegación)
    ├── capturas/                      (capturas de cada pantalla en móvil y web)
    └── prototipo/                     (pantallas HTML responsive + estilos.css y plantillas)
```

## Fase 3 — división del trabajo

La Fase 3 se dividió en 3 partes, una por integrante del equipo, agrupando las épicas de la Fase 1.
Ver el detalle de alcance y entregables de cada parte en `docs/03-uml/00-asignacion.md`.

| Parte | Integrante | Épicas | Estado |
|---|---|---|---|
| 1 | Johann-Tafur | E1 Vehículos + E2 Clientes | ✅ Validada |
| 2 | chaarlyez | E3 Reservas + E5 Autogestión de Reservas del Cliente | ✅ Validada |
| 3 | mariocardona970546 | E4 Alquileres + integración final del diagrama de clases | ✅ Validada |

Las 3 partes fueron revisadas en conjunto por coherencia (atributos, relaciones, multiplicidades y
referencias cruzadas entre casos de uso) — ver `docs/03-uml/04-revision-integracion.md`. Sin
contradicciones encontradas. Las 3 partes tienen además su propio checklist de validación de
contenido marcado y confirmado (ver sección 7 de `03-alquileres-mariocardona970546.md` para la
última en cerrarse). **Fase 3 cerrada.** Se pasa a la Fase 4 (Base de datos) en
`docs/04-base-de-datos/`.

## Fase 4 — división del trabajo

Misma mecánica que la Fase 3: se divide en 3 partes, una por integrante, conservando la misma
agrupación de entidades (quien modeló una clase en UML pasa esa clase a tabla acá). Ver el detalle
de alcance y entregables de cada parte en `docs/04-base-de-datos/00-asignacion.md`.

| Parte | Integrante | Tablas | Estado |
|---|---|---|---|
| 1 | Johann-Tafur | `vehicles` + `customers` | ✅ Validada |
| 2 | chaarlyez | `reservations` | ✅ Validada |
| 3 | mariocardona970546 | `rentals` + integración final del script SQL y diagrama ER | ✅ Validada |

Las 3 partes fueron revisadas en conjunto por coherencia (nombres, tipos, FKs, constraints) — ver
`docs/04-base-de-datos/04-revision-integracion.md`. Sin contradicciones encontradas (una corrección
menor sí se aplicó: se agregó `UNIQUE` a `rentals.reservation_id` para reflejar bien la
multiplicidad `0..1`–`0..1` de RN04). La integración final del script SQL único y el diagrama ER
completo del sistema está en la sección 5 de `03-alquileres-mariocardona970546.md`. **Fase 4
cerrada.** Se pasa a la Fase 5 (Mockup/Prototipo) en `docs/05-mockups/`.

## Fase 5 — división del trabajo

Misma mecánica que las Fases 3 y 4: 3 partes, una por integrante, con la misma agrupación por
épicas. Se prototipa el back-office del empleado además del formulario público del cliente (la
única UI que exige el MVP), para validar flujos y navegación antes de programar; si el back-office
se construye con UI o queda solo como API se decide al arrancar la Fase 6. Cada pantalla es un
único HTML responsive, en versión **web y móvil** (se revisa en 375 px y 1280 px). La base común
(estilos y plantillas) ya está creada, así que cada integrante arranca su parte sin esperar a los
demás. Ver alcance, base común, organización del equipo y entregables de cada parte en
`docs/05-mockups/00-asignacion.md`.

| Parte | Integrante | Pantallas | Estado |
|---|---|---|---|
| 1 | Johann-Tafur | E1 Vehículos + E2 Clientes | ✅ Entregada y validada |
| 2 | chaarlyez | Base común (estilos y plantillas, ✅ hecha) + E3 Reservas + E5 formulario público de reserva | ✅ Entregada y validada |
| 3 | mariocardona970546 | E4 Alquileres + integración final del prototipo | ✅ Entregada y validada |

Las 3 partes están integradas en `main` y la revisión de integración
(`docs/05-mockups/04-revision-integracion.md`) fue validada por los 3 integrantes el 2026-12-02
(PRs #8 y #9 mergeados). Las decisiones 4 a 12 (reglas de negocio) se acordó resolverlas al
arrancar la Fase 6. **Fase 5 cerrada.** Se pasa a la Fase 6 (Programa funcional).

## Cambios posteriores al cierre de fases

| # | Cambio | Fases afectadas | Estado |
|---|---|---|---|
| 01 | Borrado lógico de vehículos, clientes, reservas y alquileres (`docs/cambios/01-borrado-logico.md`) | 1, 2, 3, 4 | ✅ Validado por las 3 partes del equipo (chaarlyez, mariocardona970546, Johann-Tafur). Cerrado. |

Las Fases 1-4 siguen cerradas: el cambio se documentó sobre ellas sin reabrir el resto de su
contenido, y cada documento afectado tiene su ítem de checklist ya marcado.

## Fase 6 — división del trabajo

A diferencia de las fases anteriores (reparto parejo), la Fase 6 se divide en una **parte principal**
(el núcleo del sistema) y dos **suplementarias** (módulos CRUD de apoyo). Ver el arranque técnico,
el alcance de cada parte, las reglas de negocio a resolver y el orden de trabajo en
`docs/06-programa-funcional/00-asignacion.md`.

| Parte | Integrante | Alcance | Estado |
|---|---|---|---|
| Principal | chaarlyez | Arranque técnico + núcleo (Reservas + Alquileres) + formulario público + integración final | ⬜ Por arrancar |
| Suplementaria 1 | Johann-Tafur | Módulo Vehículos (CRUD + estados + baja lógica) | ⬜ Por arrancar |
| Suplementaria 2 | mariocardona970546 | Módulo Clientes (CRUD + reactivación + baja lógica) | ⬜ Por arrancar |
