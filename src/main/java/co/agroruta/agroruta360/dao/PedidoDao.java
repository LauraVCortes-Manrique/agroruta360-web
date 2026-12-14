package co.agroruta.agroruta360.dao;

import co.agroruta.agroruta360.model.EstadoPedido;
import co.agroruta.agroruta360.model.Pedido;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones de acceso a datos de los pedidos: inserción, consulta,
 * actualización y eliminación.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public interface PedidoDao {

    /**
     * Inserta un pedido nuevo y le asigna el identificador generado.
     *
     * @param pedido pedido sin identificador
     * @return el mismo pedido con su identificador
     */
    Pedido insertar(Pedido pedido);

    /**
     * Busca un pedido por su identificador.
     *
     * @param idPedido identificador
     * @return el pedido, o vacío si no existe
     */
    Optional<Pedido> buscarPorId(long idPedido);

    /**
     * Busca un pedido por su código.
     *
     * @param codigo código con el formato PED-AAAA-NNNN
     * @return el pedido, o vacío si no existe
     */
    Optional<Pedido> buscarPorCodigo(String codigo);

    /**
     * Lista todos los pedidos, del más reciente al más antiguo.
     *
     * @return pedidos registrados
     */
    List<Pedido> listarTodos();

    /**
     * Lista los pedidos que coinciden con un texto y un estado.
     *
     * @param texto  parte del código, del producto, del productor o del comprador; vacío para no filtrar
     * @param estado estado buscado; {@code null} para todos
     * @return pedidos que cumplen los filtros
     */
    List<Pedido> buscar(String texto, EstadoPedido estado);

    /**
     * Actualiza todos los datos de un pedido existente.
     *
     * @param pedido pedido con su identificador
     * @return {@code true} si se actualizó una fila
     */
    boolean actualizar(Pedido pedido);

    /**
     * Cambia solo el estado de un pedido.
     *
     * @param idPedido identificador
     * @param estado   nuevo estado
     * @return {@code true} si se actualizó una fila
     */
    boolean actualizarEstado(long idPedido, EstadoPedido estado);

    /**
     * Elimina un pedido.
     *
     * @param idPedido identificador
     * @return {@code true} si se eliminó una fila
     */
    boolean eliminar(long idPedido);

    /**
     * Devuelve el código de pedido más alto que empieza por un prefijo.
     *
     * @param prefijo por ejemplo {@code PED-2026-}
     * @return el último código, o vacío si no hay ninguno
     */
    Optional<String> buscarUltimoCodigo(String prefijo);
}
