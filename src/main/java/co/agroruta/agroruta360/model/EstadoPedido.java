package co.agroruta.agroruta360.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Estados de un pedido de transporte, desde su registro hasta la entrega.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public enum EstadoPedido {

    /** Registrado por el productor, sin transportador. */
    PENDIENTE("Pendiente"),

    /** Con transportador y ruta asignados. */
    ASIGNADO("Asignado"),

    /** La carga va en camino al comprador. */
    EN_RUTA("En ruta"),

    /** El comprador recibió la carga. */
    ENTREGADO("Entregado"),

    /** Anulado antes de salir de la finca. */
    CANCELADO("Cancelado");

    private final String descripcion;

    EstadoPedido(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Devuelve el texto que se muestra al usuario.
     *
     * @return descripción legible
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Indica si el pedido puede pasar de este estado al estado destino.
     *
     * @param estadoDestino estado al que se quiere cambiar
     * @return {@code true} si la transición está permitida
     */
    public boolean puedeCambiarA(EstadoPedido estadoDestino) {
        return obtenerTransicionesPermitidas().contains(estadoDestino);
    }

    /**
     * Indica si un pedido en este estado se puede eliminar del sistema.
     *
     * @return {@code true} si está pendiente o cancelado
     */
    public boolean permiteEliminar() {
        return this == PENDIENTE || this == CANCELADO;
    }

    private Set<EstadoPedido> obtenerTransicionesPermitidas() {
        return switch (this) {
            case PENDIENTE -> EnumSet.of(ASIGNADO, CANCELADO);
            case ASIGNADO -> EnumSet.of(EN_RUTA, CANCELADO);
            case EN_RUTA -> EnumSet.of(ENTREGADO);
            case ENTREGADO, CANCELADO -> EnumSet.noneOf(EstadoPedido.class);
        };
    }
}
