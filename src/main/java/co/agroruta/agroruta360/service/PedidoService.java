package co.agroruta.agroruta360.service;

import co.agroruta.agroruta360.model.EstadoPedido;
import co.agroruta.agroruta360.model.Pedido;
import co.agroruta.agroruta360.model.Producto;
import co.agroruta.agroruta360.model.Usuario;
import java.util.List;

/**
 * Operaciones de negocio del módulo de pedidos (RF04 Gestionar pedidos).
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public interface PedidoService {

    /**
     * Valida y registra un pedido nuevo, asignándole su código.
     *
     * @param pedido datos del pedido
     * @return el pedido registrado
     */
    Pedido registrarPedido(Pedido pedido);

    /**
     * Consulta un pedido por su identificador.
     *
     * @param idPedido identificador
     * @return el pedido
     */
    Pedido consultarPedido(long idPedido);

    /**
     * Consulta un pedido por su código.
     *
     * @param codigo código del pedido
     * @return el pedido
     */
    Pedido consultarPorCodigo(String codigo);

    /**
     * Lista todos los pedidos.
     *
     * @return pedidos registrados
     */
    List<Pedido> listarPedidos();

    /**
     * Busca pedidos por texto y estado.
     *
     * @param texto  texto a buscar; vacío para no filtrar
     * @param estado estado; {@code null} para todos
     * @return pedidos encontrados
     */
    List<Pedido> buscarPedidos(String texto, EstadoPedido estado);

    /**
     * Valida y actualiza los datos de un pedido pendiente.
     *
     * @param pedido pedido con su identificador y los datos nuevos
     * @return el pedido actualizado
     */
    Pedido actualizarPedido(Pedido pedido);

    /**
     * Cambia el estado de un pedido respetando el flujo permitido.
     *
     * @param idPedido    identificador
     * @param nuevoEstado estado destino
     * @return el pedido actualizado
     */
    Pedido cambiarEstado(long idPedido, EstadoPedido nuevoEstado);

    /**
     * Elimina un pedido pendiente o cancelado.
     *
     * @param idPedido identificador
     */
    void eliminarPedido(long idPedido);

    /**
     * Lista los usuarios con rol productor.
     *
     * @return productores
     */
    List<Usuario> listarProductores();

    /**
     * Lista los usuarios con rol comprador.
     *
     * @return compradores
     */
    List<Usuario> listarCompradores();

    /**
     * Lista el catálogo de productos.
     *
     * @return productos
     */
    List<Producto> listarProductos();
}
