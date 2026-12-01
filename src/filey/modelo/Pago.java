package filey.modelo;

import java.time.LocalDate;

/** Entidad Pago (tabla PAGO). Registra un pago parcial/abono asociado a una Reservacion. */
public class Pago {
    private final int id;                  // PK
    private final Reservacion reservacion; // FK reservacion_id
    private final LocalDate fechaPago;
    private final double monto;
    private final String metodoPago;
    private final String referencia;

    public Pago(int id, Reservacion reservacion, LocalDate fechaPago,
                double monto, String metodoPago, String referencia) {
        this.id = id;
        this.reservacion = reservacion;
        this.fechaPago = fechaPago;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.referencia = referencia;
    }

    public int getId() { return id; }
    public Reservacion getReservacion() { return reservacion; }
    public LocalDate getFechaPago() { return fechaPago; }
    public double getMonto() { return monto; }
    public String getMetodoPago() { return metodoPago; }
    public String getReferencia() { return referencia; }
}
