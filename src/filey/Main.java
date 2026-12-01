package filey;

import filey.bd.ConexionBD;
import filey.bd.EditorialDAO;
import filey.bd.InicializadorBD;
import filey.bd.PagoDAO;
import filey.bd.ReservacionDAO;
import filey.bd.StandDAO;
import filey.bd.jdbc.EditorialDAOJdbc;
import filey.bd.jdbc.PagoDAOJdbc;
import filey.bd.jdbc.ReservacionDAOJdbc;
import filey.bd.jdbc.StandDAOJdbc;
import filey.controlador.ConexionControlador;
import filey.controlador.EditorialControlador;
import filey.controlador.PagoControlador;
import filey.controlador.ReservacionControlador;
import filey.controlador.StandControlador;
import filey.vista.VistaConexion;
import filey.vista.VistaEditoriales;
import filey.vista.VistaPagos;
import filey.vista.VistaReservaciones;
import filey.vista.VistaStands;

import java.io.PrintStream;
import java.time.LocalDate;

/**
 * Punto de entrada: comprueba conexión, inicializa tablas/datos y ejecuta operaciones
 * de lectura, pagos y clasificación de saldos sobre Stand, Editorial, Reservacion y Pago.
 */
public class Main {
    public static void main(String[] args) {
        PrintStream out = System.out;

        ConexionBD conexion = ConexionBD.desdePropiedades();
        InicializadorBD inicializador = new InicializadorBD(conexion);

        StandDAO standDAO = new StandDAOJdbc(conexion);
        EditorialDAO editorialDAO = new EditorialDAOJdbc(conexion);
        ReservacionDAO reservacionDAO = new ReservacionDAOJdbc(conexion);
        PagoDAO pagoDAO = new PagoDAOJdbc(conexion);

        VistaConexion vistaConexion = new VistaConexion(out);
        VistaStands vistaStands = new VistaStands(out);
        VistaEditoriales vistaEditoriales = new VistaEditoriales(out);
        VistaReservaciones vistaReservaciones = new VistaReservaciones(out);
        VistaPagos vistaPagos = new VistaPagos(out);

        ConexionControlador conexionCtrl = new ConexionControlador(conexion, inicializador, vistaConexion);
        StandControlador standCtrl = new StandControlador(standDAO, vistaStands);
        EditorialControlador editorialCtrl = new EditorialControlador(editorialDAO, vistaEditoriales);
        ReservacionControlador reservacionCtrl = new ReservacionControlador(reservacionDAO, vistaReservaciones);
        PagoControlador pagoCtrl = new PagoControlador(pagoDAO, reservacionDAO, vistaPagos);

        if (!conexionCtrl.verificarConexion() || !conexionCtrl.prepararEsquema()) {
            System.exit(1);
        }

        boolean ok = standCtrl.mostrarLista()
                && editorialCtrl.mostrarLista()
                && reservacionCtrl.mostrarLista()
                && reservacionCtrl.mostrarListadosPorEstadoDePago()
                && pagoCtrl.mostrarLista();

        out.println();
        out.println("=== CONSULTA POR CLAVE ===");
        ok = ok && standCtrl.mostrarDetalle(102)
                && editorialCtrl.mostrarDetalle(1)
                && reservacionCtrl.mostrarDetalle("RES-003");

        out.println();
        out.println("=== OPERACIONES DE PAGOS ===");
        ok = ok && pagoCtrl.registrarPago("RES-002", LocalDate.of(2026, 11, 15), 2500.0, "TRANSFERENCIA", "TRF-201")
                && pagoCtrl.registrarPago("RES-002", LocalDate.of(2026, 11, 27), 5000.0, "EFECTIVO", "EFE-202")
                && pagoCtrl.mostrarPagosPorEditorialYReservacion(2, "RES-002")
                && pagoCtrl.mostrarPagosPorMes(2026, 11);

        ok = ok && reservacionCtrl.mostrarListadosPorEstadoDePago();

        if (!ok) {
            System.exit(1);
        }
    }
}
