package filey.bd;

import filey.modelo.Pago;

import java.util.List;

/** Contrato de registro y consulta de pagos de reservaciones (tabla PAGO). */
public interface PagoDAO {
    int siguienteId();
    Pago registrar(Pago pago);
    List<Pago> listarTodos();
    List<Pago> listarPorMes(int anio, int mes);
    List<Pago> listarPorEditorialYReservacion(int editorialId, String identificadorReservacion);
}
