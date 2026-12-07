<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="co.makuchi.web.modelo.Cliente,co.makuchi.web.servlet.Html" %>
<%@ include file="encabezado.jspf" %>
<%
  Cliente c = (Cliente) request.getAttribute("cliente");
  boolean edicion = c.getIdCliente() != null;
  String mensaje = (String) request.getAttribute("mensaje");
%>
<h1><%= edicion ? "Editar cliente" : "Nuevo cliente" %></h1>
<% if (mensaje != null) { %>
  <p class="aviso aviso-error" role="alert"><%= Html.e(mensaje) %></p>
<% } %>

<!-- Formulario con método POST: los datos viajan en el cuerpo de la petición y no quedan en la dirección -->
<form class="formulario" method="post" action="<%= request.getContextPath() %>/clientes">
  <input type="hidden" name="idCliente" value="<%= edicion ? c.getIdCliente() : "" %>">
  <label for="nombre">Nombre completo *</label>
  <input id="nombre" name="nombre" required maxlength="100" value="<%= Html.e(c.getNombre()) %>">
  <label for="apodo">Apodo</label>
  <input id="apodo" name="apodo" maxlength="50" value="<%= Html.e(c.getApodo()) %>">
  <label for="telefono">Celular</label>
  <input id="telefono" name="telefono" inputmode="numeric" maxlength="10" placeholder="3001234567" value="<%= Html.e(c.getTelefono()) %>">
  <label for="direccion">Dirección</label>
  <input id="direccion" name="direccion" maxlength="150" value="<%= Html.e(c.getDireccion()) %>">
  <label for="cupo">Cupo de crédito (pesos) *</label>
  <input id="cupo" name="cupo" type="number" min="0" max="10000000" step="1000" required value="<%= c.getCupo() == null ? "" : c.getCupo().stripTrailingZeros().toPlainString() %>">
  <div class="botones">
    <button type="submit"><%= edicion ? "Guardar cambios" : "Registrar cliente" %></button>
    <a class="boton secundario" href="<%= request.getContextPath() %>/clientes">Cancelar</a>
  </div>
</form>
<%@ include file="pie.jspf" %>
