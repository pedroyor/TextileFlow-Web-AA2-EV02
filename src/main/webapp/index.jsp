<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,textileflow.modelo.DetallePedido" %>
<%!
    private String textoSeguro(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;")
                    .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Detalle de pedidos | TextileFlow ERP</title>
</head>
<body>
    <h1>TextileFlow ERP</h1>
    <h2>Detalle de pedidos</h2>
    <form method="get" action="${pageContext.request.contextPath}/detalles">
        <label for="pedido">Número del pedido</label>
        <input id="pedido" name="pedido" type="number" min="1" value="${pedido}" required>
        <button type="submit">Consultar</button>
    </form>
    <% if (request.getAttribute("pedido") != null) { %>
    <h3>Registrar una variante</h3>
    <form method="post" action="${pageContext.request.contextPath}/detalles">
        <input type="hidden" name="token" value="${sessionScope.tokenFormulario}">
        <input type="hidden" name="pedido" value="${pedido}">
        <label>Variante <input name="variante" maxlength="10" required></label>
        <label>Cantidad <input name="cantidad" type="number" min="1" required></label>
        <button type="submit" name="accion" value="registrar">Registrar</button>
    </form>
    <% } %>
    <p role="status">${mensaje}</p>
    <%
        Object resultado = request.getAttribute("detalles");
        if (resultado instanceof List<?>) {
        List<?> detalles = (List<?>) resultado;
            if (detalles.isEmpty()) {
    %>
    <p>El pedido no tiene detalles registrados.</p>
    <%
            } else {
    %>
    <table border="1">
        <thead><tr><th>Pedido</th><th>Variante</th><th>Cantidad</th><th>Acciones</th></tr></thead>
        <tbody>
    <%
                for (Object elemento : detalles) {
                    DetallePedido detalle = (DetallePedido) elemento;
    %>
            <tr>
                <td><%= detalle.getIdPedido() %></td>
                <td><%= textoSeguro(detalle.getIdVariante()) %></td>
                <td><%= detalle.getCantidad() %></td>
                <td>
                    <form method="post" action="${pageContext.request.contextPath}/detalles">
                        <input type="hidden" name="token" value="${sessionScope.tokenFormulario}">
                        <input type="hidden" name="pedido" value="<%= detalle.getIdPedido() %>">
                        <input type="hidden" name="variante" value="<%= textoSeguro(detalle.getIdVariante()) %>">
                        <label>Nueva cantidad
                            <input name="cantidad" type="number" min="1" value="<%= detalle.getCantidad() %>" required>
                        </label>
                        <button type="submit" name="accion" value="actualizar">Actualizar</button>
                        <button type="submit" name="accion" value="eliminar" formnovalidate
                                onclick="return confirm('¿Eliminar esta variante del pedido?')">Eliminar</button>
                    </form>
                </td>
            </tr>
    <%
                }
    %>
        </tbody>
    </table>
    <%
            }
        }
    %>
</body>
</html>