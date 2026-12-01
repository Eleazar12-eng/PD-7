package filey.controlador;

import filey.bd.BDException;
import filey.bd.ReservacionDAO;
import filey.modelo.Reservacion;
import filey.vista.VistaReservaciones;

/** Lleva las reservaciones y los listados por estado de pago de la base de datos a la vista. */
public class ReservacionControlador {
    private final ReservacionDAO dao;
    private final VistaReservaciones vista;

    public ReservacionControlador(ReservacionDAO dao, VistaReservaciones vista) {
        this.dao = dao;
        this.vista = vista;
    }

    public boolean mostrarLista() {
        try {
            vista.mostrarLista(dao.listarTodas());
            return true;
        } catch (BDException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    public boolean mostrarDetalle(String identificador) {
        try {
            Reservacion reservacion = dao.buscarPorIdentificador(identificador);
            if (reservacion == null) {
                vista.mostrarNoEncontrado("Reservacion " + identificador);
            } else {
                vista.mostrarDetalle(reservacion);
            }
            return true;
        } catch (BDException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    public boolean mostrarListadosPorEstadoDePago() {
        try {
            vista.mostrarDosListadosPorPago(dao.listarTodas());
            return true;
        } catch (BDException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }
}
