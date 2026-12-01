package filey.vista;

import filey.modelo.Reservacion;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/** Presenta la lista de reservaciones, el detalle de una y los dos listados por estado de pago. */
public class VistaReservaciones extends VistaConsola {
    private static final String FORMATO = "%-9s %-16s %-6s %-11s %-11s %11s %11s %11s";

    public VistaReservaciones(PrintStream out) {
        super(out);
    }

    public void mostrarLista(List<Reservacion> reservaciones) {
        titulo("TABLA RESERVACION (" + reservaciones.size() + " registros)");
        imprimirTabla(reservaciones);
    }

    public void mostrarDetalle(Reservacion r) {
        out.println("Reservacion " + r.getIdentificador() + " -> " + r.getEditorial().getNombre()
                + ", stand #" + r.getStand().getNumero()
                + ", pendiente " + dinero(r.getMontoPendiente()) + " (limite " + r.getFechaLimitePago() + ")");
    }

    public void mostrarDosListadosPorPago(List<Reservacion> reservaciones) {
        List<Reservacion> conPago = new ArrayList<>();
        List<Reservacion> sinPago = new ArrayList<>();

        for (Reservacion r : reservaciones) {
            if (r.getMontoPagado() > 0) {
                conPago.add(r);
            } else {
                sinPago.add(r);
            }
        }

        titulo("LISTADO 1: RESERVACIONES CON PAGO REALIZADO (" + conPago.size() + ")");
        imprimirTabla(conPago);

        titulo("LISTADO 2: RESERVACIONES SIN PAGOS REGISTRADOS (" + sinPago.size() + ")");
        imprimirTabla(sinPago);
    }

    private void imprimirTabla(List<Reservacion> lista) {
        if (lista.isEmpty()) {
            out.println("No hay reservaciones en esta categoria.");
            return;
        }
        out.println(String.format(LOCALE, FORMATO,
                "Id", "Editorial", "Stand", "Fecha", "Limite pago", "Total", "Pagado", "Pendiente"));
        out.println(linea(94));
        for (Reservacion r : lista) {
            out.println(String.format(LOCALE, FORMATO,
                    r.getIdentificador(), r.getEditorial().getNombre(), "#" + r.getStand().getNumero(),
                    r.getFechaReservacion(), r.getFechaLimitePago(),
                    dinero(r.getMontoTotal()), dinero(r.getMontoPagado()), dinero(r.getMontoPendiente())));
        }
    }
}
