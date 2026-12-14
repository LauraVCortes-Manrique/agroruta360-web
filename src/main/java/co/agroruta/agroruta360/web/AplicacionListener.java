package co.agroruta.agroruta360.web;

import co.agroruta.agroruta360.config.ConexionBD;
import co.agroruta.agroruta360.dao.jdbc.PedidoDaoJdbc;
import co.agroruta.agroruta360.dao.jdbc.ProductoDaoJdbc;
import co.agroruta.agroruta360.dao.jdbc.UsuarioDaoJdbc;
import co.agroruta.agroruta360.service.PedidoService;
import co.agroruta.agroruta360.service.PedidoServiceImpl;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Crea los objetos compartidos de la aplicación cuando Tomcat la inicia y los
 * guarda en el contexto para que los servlets los usen.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
@WebListener
public class AplicacionListener implements ServletContextListener {

    /** Nombre del atributo del contexto donde queda el servicio de pedidos. */
    public static final String ATRIBUTO_PEDIDO_SERVICE = "pedidoService";

    /**
     * Crea el oyente; Tomcat lo instancia al desplegar la aplicación.
     */
    public AplicacionListener() {
        super();
    }

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        ServletContext contexto = evento.getServletContext();
        ConexionBD conexionBD = ConexionBD.desdeConfiguracion();
        PedidoService pedidoService = new PedidoServiceImpl(
                new PedidoDaoJdbc(conexionBD),
                new UsuarioDaoJdbc(conexionBD),
                new ProductoDaoJdbc(conexionBD));
        contexto.setAttribute(ATRIBUTO_PEDIDO_SERVICE, pedidoService);
        contexto.log("AgroRuta360 iniciada. Base de datos: " + conexionBD.getUrl());
    }
}
