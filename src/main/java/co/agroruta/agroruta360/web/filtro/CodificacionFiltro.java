package co.agroruta.agroruta360.web.filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Hace que todas las peticiones y respuestas usen UTF-8, para que tildes y eñes
 * (Chinchiná, Villamaría) lleguen bien desde los formularios.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
@WebFilter("/*")
public class CodificacionFiltro implements Filter {

    /**
     * Crea el filtro; Tomcat lo instancia al desplegar la aplicación.
     */
    public CodificacionFiltro() {
        super();
    }

    @Override
    public void doFilter(ServletRequest peticion, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        peticion.setCharacterEncoding(StandardCharsets.UTF_8.name());
        respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        cadena.doFilter(peticion, respuesta);
    }
}
