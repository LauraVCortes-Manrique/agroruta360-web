package co.agroruta.agroruta360.dao;

import co.agroruta.agroruta360.model.Producto;
import java.util.List;
import java.util.Optional;

/**
 * Consultas del catálogo de productos agrícolas.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public interface ProductoDao {

    /**
     * Lista todos los productos ordenados por nombre.
     *
     * @return catálogo de productos
     */
    List<Producto> listarTodos();

    /**
     * Busca un producto por su identificador.
     *
     * @param idProducto identificador
     * @return el producto, o vacío si no existe
     */
    Optional<Producto> buscarPorId(long idProducto);
}
