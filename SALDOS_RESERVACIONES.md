# Descripción de Saldos: Reservaciones con Pago vs. Sin Pago

Este documento describe el estado financiero de las reservaciones de **Filey**, dividiéndolas en dos listados: aquellas que ya realizaron algún pago (total o parcial) y aquellas que aún no registran abonos.

---

## 1. Estado inicial de saldos (tras cargar datos de ejemplo)

### Listado 1: Reservaciones que ya realizaron pago (Total o parcial)

Incluye las reservaciones con `montoPagado > 0`, detallando el monto cubierto y el saldo pendiente antes de su fecha límite:

| Reservación | Editorial | Stand | Monto Total | Monto Pagado | Saldo Pendiente | Fecha Límite | Estado del pago |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| **RES-001** | Editorial Sol | #101 | $16,200.00 | $16,200.00 | $0.00 | 2026-12-01 | Liquidada (100 %) |
| **RES-003** | Tinta Viva | #104 | $22,500.00 | $3,375.00 | $19,125.00 | 2026-12-05 | Abono parcial (15 %) |

- **RES-001 (Editorial Sol):** Liquidó el 100 % de su reservación en una sola exhibición el `2026-11-01` mediante transferencia (`TRF-001`), quedando sin adeudo (`$0.00`) y con el stand `#101` en estado **Ocupado**.
- **RES-003 (Tinta Viva):** Realizó un abono inicial de **$3,375.00** (15 % de anticipo) el `2026-11-05` mediante depósito (`DEP-003`). Mantiene un saldo pendiente de **$19,125.00** por cubrir antes del `2026-12-05`.
- **Subtotales Listado 1:** Total facturado `$38,700.00` | Total pagado `$19,575.00` | Saldo pendiente `$19,125.00`.

---

### Listado 2: Reservaciones sin pagos registrados (Adeudo del 100 %)

Incluye las reservaciones que aún no tienen ningún abono (`montoPagado == 0`) y deben cubrir su totalidad antes de la fecha límite:

| Reservación | Editorial | Stand | Monto Total | Monto Pagado | Saldo Pendiente | Fecha Límite | Estado del pago |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| **RES-002** | Letras Norte | #102 | $7,500.00 | $0.00 | $7,500.00 | 2026-12-03 | Sin pagos registrados |

- **RES-002 (Letras Norte):** En el estado inicial de la base de datos no cuenta con ningún pago registrado (**$0.00** abonados), por lo que adeuda el total de **$7,500.00** antes del `2026-12-03`.
- **Subtotales Listado 2:** Total facturado `$7,500.00` | Total pagado `$0.00` | Saldo pendiente `$7,500.00`.

---

### Resumen general de saldos iniciales

| Concepto | Monto |
| :--- | :---: |
| **Total facturado en reservaciones** | **$46,200.00** |
| **Total cobrado (ya pagado)** | **$19,575.00** |
| **Total pendiente por cobrar** | **$26,625.00** |

---

## 2. Estado posterior a las operaciones de pago ejecutadas en `Main`

Durante la ejecución de `Main.java`, se registran dos abonos para la reservación **RES-002** (Editorial 2 – *Letras Norte*):
1. **Pago #3:** `$2,500.00` el `2026-11-15` por `TRANSFERENCIA` (`TRF-201`).
2. **Pago #4:** `$5,000.00` el `2026-11-27` por `EFECTIVO` (`EFE-202`).

Al volver a invocar `reservacionCtrl.mostrarListadosPorEstadoDePago()`:
- **Listado 1 (Con pago realizado):** pasa a tener **3 registros** (`RES-001`, `RES-002` y `RES-003`), con `$27,075.00` cobrados y `$19,125.00` pendientes.
- **Listado 2 (Sin pagos registrados):** queda con **0 registros** (`No hay reservaciones en esta categoria.`).

---

## 3. Implementación en el código MVC

- **`VistaReservaciones.mostrarDosListadosPorPago(List<Reservacion>)`:** Clasifica la lista de reservaciones en `conPago` (`r.getMontoPagado() > 0`) y `sinPago` (`r.getMontoPagado() == 0`) e imprime ambas tablas formateadas en consola mediante `imprimirTabla(...)`.
- **`ReservacionControlador.mostrarListadosPorEstadoDePago()`:** Obtiene las reservaciones desde `ReservacionDAO.listarTodas()` y delega la presentación a `VistaReservaciones.mostrarDosListadosPorPago(...)`, capturando `BDException` si ocurre un error en BD.
