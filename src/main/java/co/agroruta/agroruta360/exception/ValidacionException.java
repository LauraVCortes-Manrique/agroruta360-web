package co.agroruta.agroruta360.exception;

import java.util.List;

/**
 * Se lanza cuando los datos de un pedido no cumplen las reglas de negocio.
 * Reúne todos los errores encontrados para mostrarlos juntos al usuario.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public class ValidacionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Mensajes de validación que se muestran al usuario. */
    private final transient List<String> errores;

    /**
     * Crea la excepción con la lista de errores.
     *
     * @param errores mensajes de validación
     */
    public ValidacionException(List<String> errores) {
        super(String.join(" ", errores));
        this.errores = List.copyOf(errores);
    }

    /**
     * Crea la excepción con un único error.
     *
     * @param error mensaje de validación
     */
    public ValidacionException(String error) {
        this(List.of(error));
    }

    /**
     * Devuelve los errores de validación.
     *
     * @return lista de mensajes, no modificable
     */
    public List<String> getErrores() {
        return errores;
    }
}
