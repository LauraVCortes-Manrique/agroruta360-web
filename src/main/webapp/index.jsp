<%@ page contentType="text/html;charset=UTF-8" import="java.time.LocalTime, java.time.ZoneId" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%!
    // Declaración JSP: método disponible en toda la página
    private String saludoSegunHora(int hora) {
        if (hora < 12) {
            return "Buenos días";
        }
        return hora < 19 ? "Buenas tardes" : "Buenas noches";
    }
%>
<%
    // Scriptlet: se calcula la hora de Colombia
    int horaActual = LocalTime.now(ZoneId.of("America/Bogota")).getHour();
%>
<c:set var="tituloPagina" value="Inicio"/>
<%@ include file="/WEB-INF/vistas/plantilla/encabezado.jspf" %>

<section class="portada-inicio">
    <p class="antetitulo"><%= saludoSegunHora(horaActual) %> · Eje Cafetero</p>
    <h1>Cada cosecha, en la ruta correcta.</h1>
    <p class="lead">Registre y siga los pedidos de transporte entre las fincas de Caldas, Risaralda y Quindío
        y los compradores que los reciben.</p>
    <div class="acciones">
        <a class="boton" href="${pageContext.request.contextPath}/pedidos?accion=nuevo">Registrar un pedido</a>
        <a class="boton boton-secundario" href="${pageContext.request.contextPath}/pedidos">Ver pedidos</a>
    </div>
</section>

<section class="tres-pasos" aria-label="Cómo funciona">
    <article><span class="num">1</span><h2>Registre</h2>
        <p>El productor indica qué lleva, cuántos kilos y para cuándo.</p></article>
    <article><span class="num">2</span><h2>Asigne</h2>
        <p>El coordinador asigna transportador y el pedido pasa a ruta.</p></article>
    <article><span class="num">3</span><h2>Entregue</h2>
        <p>El comprador recibe la carga y el pedido queda entregado.</p></article>
</section>

<%@ include file="/WEB-INF/vistas/plantilla/pie.jspf" %>
