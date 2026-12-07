<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.List,co.makuchi.web.modelo.Cliente,co.makuchi.web.servlet.Html" %>
<%@ include file="encabezado.jspf" %>
<%
  List<Cliente> clientes = (List<Cliente>) request.getAttribute("clientes");
  String mensaje = (String) request.getAttribute("mensaje");
  boolean error = Boolean.TRUE.equals(request.getAttribute("error"));
  String q = (String) request.getAttribute("q");
%>
<h1>Clientes</h1>
<% if (mensaje != null && !mensaje.isBlank()) { %>
  <p class="aviso <%= error ? "aviso-error" : "aviso-ok" %>" role="alert"><%= Html.e(mensaje) %></p>
<% } %>

<!-- Formulario con método GET: la búsqueda queda en la dirección (?q=...) y se puede repetir o compartir -->
<form class="busqueda" method="get" action="<%= request.getContextPath() %>/clientes">
  <label for="q">Buscar por nombre o apodo</label>
  <input id="q" name="q" type="search" value="<%= Html.e(q) %>" maxlength="50">
  <button type="submit">Buscar</button>
  <a class="boton secundario" href="<%= request.getContextPath() %>/clientes">Ver todos</a>
  <a class="boton" href="<%= request.getContextPath() %>/clientes?accion=nuevo">Nuevo cliente</a>
</form>

<div class="tabla">
<table>
  <thead><tr><th>Id</th><th>Nombre</th><th>Apodo</th><th>Celular</th><th class="num">Cupo</th><th class="num">Saldo</th><th class="num">Disponible</th><th>Acciones</th></tr></thead>
  <tbody>
  <% if (clientes == null || clientes.isEmpty()) { %>
    <tr><td colspan="8">No se encontraron clientes.</td></tr>
  <% } else { for (Cliente c : clientes) { %>
    <tr>
      <td><%= c.getIdCliente() %></td>
      <td><%= Html.e(c.getNombre()) %></td>
      <td><%= Html.e(c.getApodo()) %></td>
      <td><%= Html.e(c.getTelefono()) %></td>
      <td class="num"><%= Html.pesos(c.getCupo()) %></td>
      <td class="num"><%= Html.pesos(c.getSaldo()) %></td>
      <td class="num"><%= Html.pesos(c.getDisponible()) %></td>
      <td class="acciones">
        <a href="<%= request.getContextPath() %>/clientes?accion=editar&id=<%= c.getIdCliente() %>">Editar</a>
        <!-- Eliminar usa POST porque modifica datos -->
        <form method="post" action="<%= request.getContextPath() %>/clientes" onsubmit="return confirm('¿Eliminar a <%= Html.e(c.getNombre()) %>?');">
          <input type="hidden" name="accion" value="eliminar">
          <input type="hidden" name="id" value="<%= c.getIdCliente() %>">
          <button type="submit" class="enlace">Eliminar</button>
        </form>
      </td>
    </tr>
  <% } } %>
  </tbody>
</table>
</div>
<%@ include file="pie.jspf" %>
