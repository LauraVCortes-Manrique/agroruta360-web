# AgroRuta360 · Módulo web de pedidos (Servlets y JSP)

Evidencia **GA7-220501096-AA2-EV02 · Módulos de software codificados y probados**
Aprendiz: Laura Valentina Cortés Manrique · Ficha 3389037 · SENA
Instructor: Ing. Sebastián Jaramillo Patiño

Versión web del módulo de **gestión de pedidos de transporte** (RF04) de AgroRuta360. Reutiliza las
capas de modelo, DAO (JDBC) y servicio de la evidencia AA2-EV01 y agrega la capa web con
**servlets**, **formularios HTML** que usan **GET** y **POST**, y páginas **JSP**.

## Qué pide la guía y dónde está

| Requisito | Implementación |
|-----------|----------------|
| Formularios HTML con servlets | `formulario.jsp` (registro y edición), `lista.jsp` (búsqueda), `detalle.jsp` (estado y eliminación), procesados por `PedidoServlet` |
| Método GET | `doGet`: listar, filtrar (`<form method="get">`), ver, nuevo y editar |
| Método POST | `doPost`: `accion=guardar` (insertar/actualizar), `accion=estado`, `accion=eliminar`; después redirige (Post/Redirect/Get) |
| Elementos de JSP | Directivas `page`, `taglib` e `include`; declaración `<%! %>`, scriptlet `<% %>` y expresión `<%= %>` en `index.jsp`; acción `<jsp:include>` con `<jsp:param>`; lenguaje de expresiones `${...}`; JSTL `c:forEach`, `c:if`, `c:choose`, `c:url`, `c:out`, `c:set`, `c:remove`, `fmt:formatNumber`, `fn:escapeXml`; página de error con `isErrorPage` |
| Conexión a base de datos | JDBC con `PreparedStatement` (paquete `dao.jdbc`) |

## Requisitos

- JDK 21
- Apache Tomcat **10.1** (Jakarta Servlet 6.0)
- MySQL 8.0 (MySQL Server o XAMPP)
- Maven 3.9 (incluido en NetBeans e IntelliJ IDEA)

## Cómo ejecutarlo

1. En MySQL ejecute `src/main/resources/sql/01_crear_base_datos.sql` y `02_datos_prueba.sql`
   (es la misma base de datos de la evidencia AA2-EV01).
2. Revise usuario y clave en `src/main/resources/db.properties`.
3. **NetBeans:** abra la carpeta como proyecto Maven, en *Properties › Run* elija Tomcat 10.1 y
   presione *Run*. **Terminal:** `mvn package` y copie `target/agroruta360-web.war` en la carpeta
   `webapps` de Tomcat.
4. Abra `http://localhost:8080/agroruta360-web/`.

## Estructura

```
src/main/java/co/agroruta/agroruta360/
├── config/ ConexionBD                    conexión JDBC (registra el controlador en Tomcat)
├── model/ dao/ service/ exception/       capas del módulo AA2-EV01
└── web/
    ├── AplicacionListener               crea el servicio al iniciar la aplicación
    ├── filtro/CodificacionFiltro        UTF-8 en peticiones y respuestas
    ├── formulario/FormularioPedido       convierte los campos del formulario en un Pedido
    └── servlet/PedidoServlet             doGet y doPost del módulo
src/main/webapp/
├── index.jsp                             inicio (declaración, scriptlet y expresión JSP)
├── static/css/agroruta.css · static/fuentes/
└── WEB-INF/
    ├── web.xml                           bienvenida, sesión y páginas de error
    └── vistas/
        ├── plantilla/ encabezado.jspf, pie.jspf, mensaje.jsp
        ├── pedidos/ lista.jsp, formulario.jsp, detalle.jsp
        └── error.jsp
```

Las vistas están dentro de `WEB-INF`, así que solo se llega a ellas a través del servlet.

Los nombres, correos y valores de los datos de prueba son ficticios.
