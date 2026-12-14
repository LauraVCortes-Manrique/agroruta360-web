package co.agroruta.agroruta360.model;

/**
 * Roles de los usuarios de AgroRuta360.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public enum RolUsuario {

    /** Registra pedidos de transporte de su cosecha. */
    PRODUCTOR,

    /** Lleva la carga de la finca al comprador. */
    TRANSPORTADOR,

    /** Recibe y paga la carga. */
    COMPRADOR,

    /** Asigna transportadores y rutas. */
    COORDINADOR
}
