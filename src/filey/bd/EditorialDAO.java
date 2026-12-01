package filey.bd;

import filey.modelo.Editorial;

import java.util.List;

/** Contrato de lectura de la tabla EDITORIAL. */
public interface EditorialDAO {
    List<Editorial> listarTodas();
    Editorial buscarPorId(int id);
}
