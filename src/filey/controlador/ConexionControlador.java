package filey.controlador;

import filey.bd.BDException;
import filey.bd.ConexionBD;
import filey.bd.InicializadorBD;
import filey.vista.VistaConexion;

/** Comprueba la conexión a la base de datos y deja las tablas listas. */
public class ConexionControlador {
    private final ConexionBD conexion;
    private final InicializadorBD inicializador;
    private final VistaConexion vista;

    public ConexionControlador(ConexionBD conexion, InicializadorBD inicializador, VistaConexion vista) {
        this.conexion = conexion;
        this.inicializador = inicializador;
        this.vista = vista;
    }

    public boolean verificarConexion() {
        try {
            vista.mostrarExito(conexion.probar());
            return true;
        } catch (BDException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    public boolean prepararEsquema() {
        try {
            inicializador.crearEsquemaYDatos();
            vista.mostrarEsquemaListo();
            return true;
        } catch (BDException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }
}
