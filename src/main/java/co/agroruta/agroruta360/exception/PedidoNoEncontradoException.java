package co.agroruta.agroruta360.exception;

/**
 * Se lanza cuando se busca un pedido que no existe.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public class PedidoNoEncontradoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción indicando qué se buscó.
     *
     * @param criterio identificador o código buscado
     */
    public PedidoNoEncontradoException(String criterio) {
        super("No existe un pedido con " + criterio);
    }
}
