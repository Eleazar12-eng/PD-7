package filey.vista;

import filey.modelo.Pago;

import java.io.PrintStream;
import java.util.List;

/** Presenta el registro y listados de pagos de reservaciones. */
public class VistaPagos extends VistaConsola {
    private static final String FORMATO = "%-4s %-9s %-16s %-11s %11s %-14s %-12s";

    public VistaPagos(PrintStream out) {
        super(out);
    }

    public void mostrarPagoRegistrado(Pago pago, double saldoPendiente) {
        out.println("Pago #" + pago.getId() + " registrado -> Reservacion "
                + pago.getReservacion().getIdentificador()
                + " (" + pago.getReservacion().getEditorial().getNombre() + "), monto "
                + dinero(pago.getMonto()) + ", fecha " + pago.getFechaPago()
                + ", pendiente " + dinero(saldoPendiente));
    }

    public void mostrarLista(List<Pago> pagos, String encabezado) {
        titulo(encabezado + " (" + pagos.size() + " registros)");
        if (pagos.isEmpty()) {
            out.println("No hay pagos registrados para este criterio.");
            return;
        }
        out.println(String.format(LOCALE, FORMATO,
                "Id", "Reserv.", "Editorial", "Fecha", "Monto", "Metodo", "Referencia"));
        out.println(linea(84));
        for (Pago p : pagos) {
            out.println(String.format(LOCALE, FORMATO,
                    p.getId(),
                    p.getReservacion().getIdentificador(),
                    p.getReservacion().getEditorial().getNombre(),
                    p.getFechaPago(),
                    dinero(p.getMonto()),
                    p.getMetodoPago(),
                    p.getReferencia()));
        }
    }
}
