package co.agroruta.agroruta360.exception;

/**
 * Error al leer o escribir en la base de datos. Envuelve la {@code SQLException}
 * original para que las capas superiores no dependan de JDBC.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public class AccesoDatosException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con su mensaje y la causa original.
     *
     * @param mensaje descripción del problema
     * @param causa   excepción que lo originó
     */
    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
