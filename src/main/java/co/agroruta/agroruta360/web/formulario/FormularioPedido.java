package co.agroruta.agroruta360.web.formulario;

import co.agroruta.agroruta360.model.Pedido;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Convierte los campos de texto del formulario HTML de pedidos en un objeto
 * {@link Pedido}, anotando los errores de formato (números o fechas mal escritos).
 * Las reglas de negocio las valida después el servicio.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public class FormularioPedido {

    private final Pedido pedido;
    private final List<String> errores;

    private FormularioPedido(Pedido pedido, List<String> errores) {
        this.pedido = pedido;
        this.errores = errores;
    }

    /**
     * Lee los parámetros enviados por el formulario.
     *
     * @param peticion petición HTTP con los campos del formulario
     * @return formulario con el pedido leído y sus errores de formato
     */
    public static FormularioPedido desdePeticion(HttpServletRequest peticion) {
        List<String> errores = new ArrayList<>();
        Pedido pedido = new Pedido();
        String idTexto = peticion.getParameter("idPedido");
        if (idTexto != null && !idTexto.isBlank()) {
            pedido.setIdPedido(leerEntero(idTexto, "El identificador del pedido", errores));
        }
        pedido.setIdProductor(leerEntero(peticion.getParameter("idProductor"), "El productor", errores));
        pedido.setIdComprador(leerEntero(peticion.getParameter("idComprador"), "El comprador", errores));
        pedido.setIdProducto(leerEntero(peticion.getParameter("idProducto"), "El producto", errores));
        pedido.setCantidadKg(leerDecimal(peticion.getParameter("cantidadKg"), "La cantidad", errores));
        pedido.setPrecioKg(leerDecimal(peticion.getParameter("precioKg"), "El precio por kilogramo", errores));
        pedido.setMunicipioOrigen(limpiar(peticion.getParameter("municipioOrigen")));
        pedido.setMunicipioDestino(limpiar(peticion.getParameter("municipioDestino")));
        pedido.setFechaRecogida(leerFecha(peticion.getParameter("fechaRecogida"), errores));
        return new FormularioPedido(pedido, errores);
    }

    /**
     * Devuelve el pedido armado con los datos del formulario.
     *
     * @return pedido, posiblemente con campos vacíos si había errores
     */
    public Pedido getPedido() {
        return pedido;
    }

    /**
     * Devuelve los errores de formato encontrados.
     *
     * @return lista de errores; vacía si todo se pudo leer
     */
    public List<String> getErrores() {
        return List.copyOf(errores);
    }

    private static long leerEntero(String texto, String etiqueta, List<String> errores) {
        if (texto == null || texto.isBlank()) {
            errores.add(etiqueta + " es obligatorio.");
            return 0L;
        }
        try {
            return Long.parseLong(texto.trim());
        } catch (NumberFormatException excepcion) {
            errores.add(etiqueta + " no es válido.");
            return 0L;
        }
    }

    private static BigDecimal leerDecimal(String texto, String etiqueta, List<String> errores) {
        if (texto == null || texto.isBlank()) {
            errores.add(etiqueta + " es obligatorio.");
            return null;
        }
        try {
            return new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException excepcion) {
            errores.add(etiqueta + " debe ser un número, por ejemplo 250 o 1500.50.");
            return null;
        }
    }

    private static LocalDate leerFecha(String texto, List<String> errores) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException excepcion) {
            errores.add("La fecha de recogida no tiene un formato válido.");
            return null;
        }
    }

    private static String limpiar(String texto) {
        return texto == null ? null : texto.trim();
    }
}
