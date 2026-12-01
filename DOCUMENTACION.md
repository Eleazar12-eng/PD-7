# FILEY – MVC + capa de base de datos (JDBC) + Administración de Pagos y Saldos

Documentación completa del sistema **Filey** con las entidades **Stand**, **Editorial**, **Reservación** y **Pago**, implementado bajo el patrón **MVC** con una **capa de BD** desacoplada mediante interfaces DAO, implementaciones JDBC y **H2 en memoria**.

## Índice

1. [Estructura del repositorio](#1-estructura-del-repositorio)
2. [Arquitectura por capas](#2-arquitectura-por-capas)
3. [Diagrama de Entidad-Relación](#3-diagrama-de-entidad-relación)
4. [Diagrama de clases](#4-diagrama-de-clases)
5. [Cambios en entidades y relaciones al incorporar PAGOS](#5-cambios-en-entidades-y-relaciones-al-incorporar-pagos)
6. [Estrategia de división de operaciones CRUD (incluyendo PAGOS)](#6-estrategia-de-división-de-operaciones-crud-incluyendo-pagos)
7. [Clasificación de saldos: reservaciones con pago vs. sin pago](#7-clasificación-de-saldos-reservaciones-con-pago-vs-sin-pago)
8. [Manejo de excepciones en la capa de BD](#8-manejo-de-excepciones-en-la-capa-de-bd)
9. [Cómo funcionan las operaciones de lectura y pagos (secuencia)](#9-cómo-funcionan-las-operaciones-de-lectura-y-pagos-secuencia)
10. [Datos de ejemplo iniciales](#10-datos-de-ejemplo-iniciales)
11. [Qué muestra `Main`](#11-qué-muestra-main)
12. [Compilar y ejecutar](#12-compilar-y-ejecutar)

---

## 1. Estructura del repositorio

```
.
├── README.md
├── DOCUMENTACION.md
├── SALDOS_RESERVACIONES.md           Reporte detallado de saldos (con pago vs. sin pago)
├── .gitignore
├── lib/                              Aquí va h2-*.jar (ver lib/LEEME.txt)
├── docs/
│   └── diagramas/                    er, clases, capas y secuencia (.mmd y .png)
└── src/filey/
    ├── Main.java                     Ensambla las capas y ejecuta operaciones de BD, Pagos y Saldos
    ├── modelo/
    │   ├── Stand.java
    │   ├── Editorial.java
    │   ├── Reservacion.java
    │   ├── Pago.java
    │   ├── EstadoStand.java
    │   └── InfoConexion.java
    ├── bd/
    │   ├── ConexionBD.java
    │   ├── InicializadorBD.java
    │   ├── BDException.java
    │   ├── StandDAO.java
    │   ├── EditorialDAO.java
    │   ├── ReservacionDAO.java
    │   ├── PagoDAO.java
    │   └── jdbc/
    │       ├── StandDAOJdbc.java
    │       ├── EditorialDAOJdbc.java
    │       ├── ReservacionDAOJdbc.java
    │       └── PagoDAOJdbc.java
    ├── controlador/
    │   ├── ConexionControlador.java
    │   ├── StandControlador.java
    │   ├── EditorialControlador.java
    │   ├── ReservacionControlador.java
    │   └── PagoControlador.java
    └── vista/
        ├── VistaConsola.java
        ├── VistaConexion.java
        ├── VistaStands.java
        ├── VistaEditoriales.java
        ├── VistaReservaciones.java
        └── VistaPagos.java
```

## 2. Arquitectura por capas

![Capas](docs/diagramas/capas.png)

| Capa | Paquete | Responsabilidad | Restricción |
|------|---------|-----------------|-------------|
| **Modelo** | `filey.modelo` | Entidades (`Stand`, `Editorial`, `Reservacion`, `Pago`) y DTOs/enums (`EstadoStand`, `InfoConexion`). | Sin JDBC, SQL ni salida a consola. |
| **Capa de BD** | `filey.bd`, `filey.bd.jdbc` | Conexión (`ConexionBD`), inicialización (`InicializadorBD`), interfaces DAO, implementaciones JDBC y `BDException`. | Sin conocer controladores ni vistas. |
| **Controlador** | `filey.controlador` | Orquesta casos de uso (lecturas, registro de pagos, consultas de pagos y clasificación por estado de pago). | Sin SQL ni formato de consola. |
| **Vista** | `filey.vista` | Formatea y presenta información, listados de saldos o errores en consola. | Sin acceso a BD ni controladores. |

## 3. Diagrama de Entidad-Relación

![Diagrama ER](docs/diagramas/er.png)

```mermaid
erDiagram
    EDITORIAL ||--o{ RESERVACION : "hace"
    STAND ||--o{ RESERVACION : "es reservado en"
    RESERVACION ||--o{ PAGO : "recibe"

    EDITORIAL {
        int id PK
        varchar nombre
        varchar correo
        boolean aprobada
    }

    STAND {
        int numero PK
        double ancho
        double largo
        double costo_m2
        varchar estado "DISPONIBLE, RESERVADO, OCUPADO, BLOQUEADO"
    }

    RESERVACION {
        varchar identificador PK
        int editorial_id FK
        int stand_numero FK
        date fecha_reservacion
        date fecha_limite_pago
        double monto_total
        double monto_pagado
    }

    PAGO {
        int id PK
        varchar reservacion_id FK
        date fecha_pago
        double monto
        varchar metodo_pago
        varchar referencia
    }
```

## 4. Diagrama de clases

![Diagrama de clases](docs/diagramas/clases.png)

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[])$ void
    }

    class Stand {
        -int numero
        -double ancho
        -double largo
        -double costoPorM2
        -EstadoStand estado
        +calcularArea() double
        +calcularCostoTotal() double
    }
    class Editorial {
        -int id
        -String nombre
        -String correo
        -boolean aprobada
    }
    class Reservacion {
        -String identificador
        -Editorial editorial
        -Stand stand
        -LocalDate fechaReservacion
        -LocalDate fechaLimitePago
        -double montoTotal
        -double montoPagado
        +getMontoPendiente() double
    }
    class Pago {
        -int id
        -Reservacion reservacion
        -LocalDate fechaPago
        -double monto
        -String metodoPago
        -String referencia
    }
    class EstadoStand {
        <<enumeration>>
        DISPONIBLE
        RESERVADO
        OCUPADO
        BLOQUEADO
        +getColor() String
        +texto() String
    }
    class InfoConexion {
        -String url
        -String producto
        -String version
        -String driver
    }

    class ConexionBD {
        -String url
        -String usuario
        -String clave
        +desdePropiedades()$ ConexionBD
        +obtener() Connection
        +probar() InfoConexion
    }
    class InicializadorBD {
        +crearEsquemaYDatos() void
    }
    class BDException {
        <<RuntimeException>>
    }

    class StandDAO {
        <<interface>>
        +listarTodos() List~Stand~
        +buscarPorNumero(int) Stand
    }
    class EditorialDAO {
        <<interface>>
        +listarTodas() List~Editorial~
        +buscarPorId(int) Editorial
    }
    class ReservacionDAO {
        <<interface>>
        +listarTodas() List~Reservacion~
        +buscarPorIdentificador(String) Reservacion
        +actualizarMontoPagado(String, double) void
    }
    class PagoDAO {
        <<interface>>
        +registrar(Pago) Pago
        +listarTodos() List~Pago~
        +listarPorMes(int, int) List~Pago~
        +listarPorEditorialYReservacion(int, String) List~Pago~
        +siguienteId() int
    }

    class StandDAOJdbc
    class EditorialDAOJdbc
    class ReservacionDAOJdbc
    class PagoDAOJdbc

    class ConexionControlador {
        +verificarConexion() boolean
        +prepararEsquema() boolean
    }
    class StandControlador {
        +mostrarLista() boolean
        +mostrarDetalle(int) boolean
    }
    class EditorialControlador {
        +mostrarLista() boolean
        +mostrarDetalle(int) boolean
    }
    class ReservacionControlador {
        +mostrarLista() boolean
        +mostrarDetalle(String) boolean
        +mostrarListadosPorEstadoDePago() boolean
    }
    class PagoControlador {
        +registrarPago(String, LocalDate, double, String, String) boolean
        +mostrarLista() boolean
        +mostrarPagosPorMes(int, int) boolean
        +mostrarPagosPorEditorialYReservacion(int, String) boolean
    }

    class VistaConsola {
        <<abstract>>
        #PrintStream out
        +mostrarError(String) void
        +mostrarNoEncontrado(String) void
    }
    class VistaConexion
    class VistaStands
    class VistaEditoriales
    class VistaReservaciones {
        +mostrarLista(List~Reservacion~) void
        +mostrarDetalle(Reservacion) void
        +mostrarDosListadosPorPago(List~Reservacion~) void
    }
    class VistaPagos

    Stand --> EstadoStand
    Reservacion --> Editorial
    Reservacion --> Stand
    Pago --> Reservacion

    StandDAO <|.. StandDAOJdbc
    EditorialDAO <|.. EditorialDAOJdbc
    ReservacionDAO <|.. ReservacionDAOJdbc
    PagoDAO <|.. PagoDAOJdbc

    StandDAOJdbc --> ConexionBD
    EditorialDAOJdbc --> ConexionBD
    ReservacionDAOJdbc --> ConexionBD
    PagoDAOJdbc --> ConexionBD
    InicializadorBD --> ConexionBD
    ConexionBD ..> InfoConexion : crea
    StandDAOJdbc ..> BDException : lanza
    EditorialDAOJdbc ..> BDException : lanza
    ReservacionDAOJdbc ..> BDException : lanza
    PagoDAOJdbc ..> BDException : lanza

    StandControlador --> StandDAO
    StandControlador --> VistaStands
    EditorialControlador --> EditorialDAO
    EditorialControlador --> VistaEditoriales
    ReservacionControlador --> ReservacionDAO
    ReservacionControlador --> VistaReservaciones
    PagoControlador --> PagoDAO
    PagoControlador --> ReservacionDAO
    PagoControlador --> VistaPagos
    ConexionControlador --> ConexionBD
    ConexionControlador --> InicializadorBD
    ConexionControlador --> VistaConexion

    VistaConsola <|-- VistaConexion
    VistaConsola <|-- VistaStands
    VistaConsola <|-- VistaEditoriales
    VistaConsola <|-- VistaReservaciones
    VistaConsola <|-- VistaPagos

    Main ..> ConexionControlador
    Main ..> StandControlador
    Main ..> EditorialControlador
    Main ..> ReservacionControlador
    Main ..> PagoControlador
```

## 5. Cambios en entidades y relaciones al incorporar PAGOS

* **Entidades existentes (`Stand`, `Editorial`, `Reservacion`):** Se conservan sus atributos principales. En `ReservacionDAO` y `ReservacionDAOJdbc` se agrega `actualizarMontoPagado(String identificador, double nuevoMontoPagado)` para mantener sincronizado el acumulado pagado de cada reservación al registrar abonos parciales.
* **Nueva entidad `Pago` (`filey.modelo.Pago`) y tabla `PAGO`:** Registra cada abono/pago parcial realizado sobre una reservación (`id`, `reservacion`, `fechaPago`, `monto`, `metodoPago`, `referencia`) con llave foránea hacia `reservacion.identificador` y restricción `CHECK (monto > 0)`.
* **Nueva relación `RESERVACION ||--o{ PAGO` (1 a N):** Una reservación puede recibir cero, uno o múltiples pagos parciales antes de `fecha_limite_pago`.

## 6. Estrategia de división de operaciones CRUD (incluyendo PAGOS)

| Entidad | Interfaz / Clase JDBC | Create | Read | Update | Delete |
|---------|-----------------------|--------|------|--------|--------|
| **Stand** | `StandDAO` / `StandDAOJdbc` | `insertar(Stand)` *(proyectado)* | `listarTodos()`, `buscarPorNumero(int)` *(implementado)* | `actualizarEstado(int, EstadoStand)` *(proyectado)* | `eliminar(int)` *(proyectado)* |
| **Editorial** | `EditorialDAO` / `EditorialDAOJdbc` | `insertar(Editorial)` *(proyectado)* | `listarTodas()`, `buscarPorId(int)` *(implementado)* | `actualizar(Editorial)` *(proyectado)* | `eliminar(int)` *(proyectado)* |
| **Reservacion** | `ReservacionDAO` / `ReservacionDAOJdbc` | `insertar(Reservacion)` *(proyectado)* | `listarTodas()`, `buscarPorIdentificador(String)` *(implementado)* | `actualizarMontoPagado(String, double)` *(implementado)* | `eliminar(String)` *(proyectado)* |
| **Pago** | `PagoDAO` / `PagoDAOJdbc` | `registrar(Pago)`, `siguienteId()` *(implementado)* | `listarTodos()`, `listarPorMes(int, int)`, `listarPorEditorialYReservacion(int, String)` *(implementado)* | `actualizar(Pago)` *(proyectado)* | `eliminar(int)` *(proyectado)* |

## 7. Clasificación de saldos: reservaciones con pago vs. sin pago

El sistema permite visualizar las reservaciones separadas en dos listados mediante `ReservacionControlador.mostrarListadosPorEstadoDePago()` y `VistaReservaciones.mostrarDosListadosPorPago(List<Reservacion>)`:

1. **Listado 1 – Reservaciones con pago realizado (`montoPagado > 0`):** Muestra las reservaciones que ya tienen al menos un abono (total o parcial) y su saldo pendiente. En los datos iniciales incluye `RES-001` (liquidada al 100 %, `$0.00` pendiente) y `RES-003` (abono del 15 %, `$19,125.00` pendientes).
2. **Listado 2 – Reservaciones sin pagos registrados (`montoPagado == 0`):** Muestra las reservaciones con adeudo íntegro. En los datos iniciales incluye `RES-002` (`$7,500.00` pendientes).

Ver el desglose completo en [`SALDOS_RESERVACIONES.md`](SALDOS_RESERVACIONES.md).

## 8. Manejo de excepciones en la capa de BD

El paquete `filey.bd` define **`filey.bd.BDException`** (`src/filey/bd/BDException.java`), subclase de `RuntimeException` (`serialVersionUID = 1L`) con constructor `BDException(String mensaje, Throwable causa)` que envuelve `SQLException`.

| Clase y método | Cuándo se dispara | Argumento `mensaje` | Argumento `causa` |
|----------------|-------------------|---------------------|-------------------|
| `ConexionBD.probar()` | Falla `obtener()`, `isValid(2)` es `false` o falla `getMetaData()` | `"No se pudo conectar a la base de datos (" + url + "): " + e.getMessage() + pistaSiFaltaDriver(e)` | `SQLException e` |
| `InicializadorBD.crearEsquemaYDatos()` | Error SQL al crear tablas o insertar datos iniciales | `"No se pudo inicializar la base de datos: " + e.getMessage()` | `SQLException e` |
| `StandDAOJdbc.listarTodos()` | Error SQL al leer `stand` | `"Error al leer la tabla STAND: " + e.getMessage()` | `SQLException e` |
| `StandDAOJdbc.buscarPorNumero(int)` | Error SQL al buscar stand por número | `"Error al buscar el stand " + numero + ": " + e.getMessage()` | `SQLException e` |
| `EditorialDAOJdbc.listarTodas()` | Error SQL al leer `editorial` | `"Error al leer la tabla EDITORIAL: " + e.getMessage()` | `SQLException e` |
| `EditorialDAOJdbc.buscarPorId(int)` | Error SQL al buscar editorial por id | `"Error al buscar la editorial " + id + ": " + e.getMessage()` | `SQLException e` |
| `ReservacionDAOJdbc.listarTodas()` | Error SQL al leer `reservacion` con `JOIN` | `"Error al leer la tabla RESERVACION: " + e.getMessage()` | `SQLException e` |
| `ReservacionDAOJdbc.buscarPorIdentificador(String)` | Error SQL al buscar reservación por identificador | `"Error al buscar la reservación " + identificador + ": " + e.getMessage()` | `SQLException e` |
| `ReservacionDAOJdbc.actualizarMontoPagado(String, double)` | Error SQL al actualizar `monto_pagado` | `"Error al actualizar monto pagado de la reservación " + identificador + ": " + e.getMessage()` | `SQLException e` |
| `PagoDAOJdbc.registrar(Pago)` | Error SQL al insertar en `pago` | `"Error al registrar el pago #" + pago.getId() + ": " + e.getMessage()` | `SQLException e` |
| `PagoDAOJdbc.listarTodos()` | Error SQL al listar pagos | `"Error al leer la tabla PAGO: " + e.getMessage()` | `SQLException e` |
| `PagoDAOJdbc.listarPorMes(int, int)` | Error SQL al consultar pagos por mes | `"Error al consultar pagos del mes " + anio + "-" + String.format("%02d", mes) + ": " + e.getMessage()` | `SQLException e` |
| `PagoDAOJdbc.listarPorEditorialYReservacion(int, String)` | Error SQL al consultar pagos por editorial y reservación | `"Error al consultar pagos de la editorial " + editorialId + " y reservación " + identificadorReservacion + ": " + e.getMessage()` | `SQLException e` |
| `PagoDAOJdbc.siguienteId()` | Error SQL al obtener el siguiente `id` en `pago` | `"Error al calcular el siguiente id de pago: " + e.getMessage()` | `SQLException e` |

## 9. Cómo funcionan las operaciones de lectura y pagos (secuencia)

![Secuencia](docs/diagramas/secuencia.png)

## 10. Datos de ejemplo iniciales

- **Editoriales:** 1 (`Editorial Sol`, aprobada), 2 (`Letras Norte`, aprobada), 3 (`Papel Nuevo`, no aprobada), 4 (`Tinta Viva`, aprobada).
- **Stands:** 101 (`OCUPADO`), 102 (`RESERVADO`), 103 (`DISPONIBLE`), 104 (`OCUPADO`), 105 (`DISPONIBLE`), 106 (`BLOQUEADO`).
- **Reservaciones:** `RES-001` (`$16,200.00` pagados / `$0.00` pendientes), `RES-002` (`$0.00` pagados / `$7,500.00` pendientes), `RES-003` (`$3,375.00` pagados / `$19,125.00` pendientes).
- **Pagos iniciales:** Pago #1 (`RES-001`, `$16,200.00`) y Pago #2 (`RES-003`, `$3,375.00`).

## 11. Qué muestra `Main`

1. Verifica la conexión a la base de datos y crea las tablas (`EDITORIAL`, `STAND`, `RESERVACION`, `PAGO`).
2. Muestra listados y consultas por clave de **Stands**, **Editoriales** y **Reservaciones**.
3. Imprime los **dos listados de saldos** (reservaciones con pago realizado vs. reservaciones sin pagos registrados) en el estado inicial.
4. Registra dos abonos sobre `RES-002`, consulta los pagos por editorial/reservación y por mes, y vuelve a imprimir los dos listados de saldos actualizados.

## 12. Compilar y ejecutar

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "out;lib/*" filey.Main
```
