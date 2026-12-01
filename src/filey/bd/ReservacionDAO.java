package filey.bd;

import filey.modelo.Reservacion;

import java.util.List;

/** Contrato de acceso a la tabla RESERVACION (unida con su editorial y su stand). */
public interface ReservacionDAO {
    List<Reservacion> listarTodas();
    Reservacion buscarPorIdentificador(String identificador);
    void actualizarMontoPagado(String identificador, double nuevoMontoPagado);
}
