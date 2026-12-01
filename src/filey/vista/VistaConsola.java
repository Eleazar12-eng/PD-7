package filey.vista;

import java.io.PrintStream;
import java.util.Locale;

/** Base de las vistas de consola. */
public abstract class VistaConsola {
    protected static final Locale LOCALE = Locale.US;
    protected final PrintStream out;

    protected VistaConsola(PrintStream out) {
        this.out = out;
    }

    protected void titulo(String texto) {
        out.println();
        out.println("=== " + texto + " ===");
    }

    protected String linea(int largo) {
        return "-".repeat(largo);
    }

    protected String dinero(double valor) {
        return String.format(LOCALE, "$%,.2f", valor);
    }

    public void mostrarError(String mensaje) {
        out.println("[ERROR] " + mensaje);
    }

    public void mostrarNoEncontrado(String que) {
        out.println(que + ": no encontrado");
    }
}
