# Pruebas del módulo web (servlets)

`sesion_http_servlets.txt` es el resultado real de 18 peticiones HTTP enviadas el 14 de diciembre
de 2026 a `PedidoServlet`. Cubre:

- **GET**: lista, búsqueda con el formulario GET (texto «café» + estado Asignado), formulario de
  nuevo pedido, formulario de edición y detalle.
- **POST**: registro inválido (responde 422 y vuelve al formulario con los errores), registro válido
  (302 → detalle con el mensaje en la sesión), edición, cambio de estado, regla de negocio
  rechazada y eliminación.
- **Errores**: pedido inexistente (404), identificador no numérico (400) y acción desconocida (400).

Cómo se ejecutó: los servlets, el filtro y el oyente del proyecto se montaron en un servidor
Jetty 12 (compatible con Jakarta Servlet 6.0, igual que Tomcat 10.1) con la base de datos
Apache Derby y el mismo esquema de MySQL. En ese servidor no había motor JSP, por eso cada
página JSP se reemplazó por una vista de prueba que imprime a qué JSP se reenvió la petición y con
qué datos (líneas `VISTA ...`). Las páginas JSP se ejecutan en Tomcat 10.1, como indica el README.
