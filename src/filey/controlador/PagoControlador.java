package filey.controlador;

import filey.bd.BDException;
import filey.bd.PagoDAO;
import filey.bd.ReservacionDAO;
import filey.modelo.Pago;
import filey.modelo.Reservacion;
import filey.vista.VistaPagos;

import java.time.LocalDate;

/** Administra el registro de pagos parciales y consultas de pagos por mes o por editorial y reservacion. */
public class PagoControlador {
    private final PagoDAO pagoDAO;
    private final ReservacionDAO reservacionDAO;
    private final VistaPagos vista;

    public PagoControlador(PagoDAO pagoDAO, ReservacionDAO reservacionDAO, VistaPagos vista) {
        this.pagoDAO = pagoDAO;
        this.reservacionDAO = reservacionDAO;
        this.vista = vista;
    }

    public boolean registrarPago(String identificadorReservacion, LocalDate fechaPago,
                                 double monto, String metodoPago, String referencia) {
        try {
            Reservacion reservacion = reservacionDAO.buscarPorIdentificador(identificadorReservacion);
            if (reservacion == null) {
                vista.mostrarNoEncontrado("Reservacion " + identificadorReservacion);
                return false;
            }
            if (monto <= 0) {
                vista.mostrarError("El monto del pago debe ser mayor a cero.");
                return false;
            }
            if (fechaPago.isAfter(reservacion.getFechaLimitePago())) {
                vista.mostrarError("La fecha de pago (" + fechaPago + ") excede la fecha limite ("
                        + reservacion.getFechaLimitePago() + ").");
                return false;
            }
            double pendiente = reservacion.getMontoPendiente();
            if (monto > pendiente + 0.0001) {
                vista.mostrarError("El monto (" + monto + ") excede el saldo pendiente (" + pendiente + ").");
                return false;
            }

            int nuevoId = pagoDAO.siguienteId();
            Pago pago = new Pago(nuevoId, reservacion, fechaPago, monto, metodoPago, referencia);
            pagoDAO.registrar(pago);

            double nuevoPagado = reservacion.getMontoPagado() + monto;
            reservacionDAO.actualizarMontoPagado(reservacion.getIdentificador(), nuevoPagado);

            double nuevoPendiente = Math.max(0.0, reservacion.getMontoTotal() - nuevoPagado);
            vista.mostrarPagoRegistrado(pago, nuevoPendiente);
            return true;
        } catch (BDException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    public boolean mostrarLista() {
        try {
            vista.mostrarLista(pagoDAO.listarTodos(), "TABLA PAGO");
            return true;
        } catch (BDException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    public boolean mostrarPagosPorMes(int anio, int mes) {
        try {
            String etiqueta = String.format("PAGOS DEL MES %04d-%02d", anio, mes);
            vista.mostrarLista(pagoDAO.listarPorMes(anio, mes), etiqueta);
            return true;
        } catch (BDException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    public boolean mostrarPagosPorEditorialYReservacion(int editorialId, String identificadorReservacion) {
        try {
            String etiqueta = "PAGOS DE EDITORIAL #" + editorialId + " - RESERVACION " + identificadorReservacion;
            vista.mostrarLista(pagoDAO.listarPorEditorialYReservacion(editorialId, identificadorReservacion), etiqueta);
            return true;
        } catch (BDException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }
}
