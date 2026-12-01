package filey.bd;

import filey.modelo.Stand;

import java.util.List;

/** Contrato de lectura de la tabla STAND. */
public interface StandDAO {
    List<Stand> listarTodos();
    Stand buscarPorNumero(int numero);
}
