package co.makuchi.web.servlet;

import co.makuchi.web.dao.ClienteDAO;
import co.makuchi.web.dao.DatoInvalidoException;
import co.makuchi.web.modelo.Cliente;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * Controlador de clientes. GET: listar, buscar y mostrar el formulario. POST: registrar, actualizar y eliminar.
 * Después de cada POST redirige a la lista (patrón Post/Redirect/Get) con un mensaje.
 */
@WebServlet("/clientes")
public class ClienteServlet extends HttpServlet {

    private final ClienteDAO dao = new ClienteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = valor(req.getParameter("accion"), "listar");
        try {
            switch (accion) {
                case "nuevo" -> {
                    req.setAttribute("cliente", new Cliente());
                    mostrar(req, resp, "formulario");
                }
                case "editar" -> {
                    Cliente cliente = dao.consultarPorId(Integer.parseInt(req.getParameter("id"))).orElse(null);
                    if (cliente == null) {
                        redirigir(req, resp, "El cliente no existe.", true);
                        return;
                    }
                    req.setAttribute("cliente", cliente);
                    mostrar(req, resp, "formulario");
                }
                default -> {
                    String q = valor(req.getParameter("q"), "");
                    req.setAttribute("q", q);
                    req.setAttribute("clientes", dao.consultar(q));
                    req.setAttribute("mensaje", req.getParameter("mensaje"));
                    req.setAttribute("error", "1".equals(req.getParameter("error")));
                    mostrar(req, resp, "clientes");
                }
            }
        } catch (SQLException | NumberFormatException e) {
            log("Error al consultar clientes", e);
            req.setAttribute("clientes", java.util.List.of());
            req.setAttribute("mensaje", "No se pudo consultar la base de datos. Intente de nuevo.");
            req.setAttribute("error", true);
            mostrar(req, resp, "clientes");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = valor(req.getParameter("accion"), "guardar");
        try {
            if ("eliminar".equals(accion)) {
                int id = Integer.parseInt(req.getParameter("id"));
                dao.eliminar(id);
                redirigir(req, resp, "Cliente eliminado.", false);
                return;
            }
            Cliente cliente = leerFormulario(req);
            if (cliente.getIdCliente() == null) {
                dao.insertar(cliente);
                redirigir(req, resp, "Cliente «" + cliente.getNombre() + "» registrado.", false);
            } else {
                dao.actualizar(cliente);
                redirigir(req, resp, "Cliente «" + cliente.getNombre() + "» actualizado.", false);
            }
        } catch (DatoInvalidoException e) {
            if ("eliminar".equals(accion)) {
                redirigir(req, resp, e.getMessage(), true);
                return;
            }
            // Vuelve al formulario conservando lo que escribió el usuario
            req.setAttribute("cliente", leerFormularioSinValidar(req));
            req.setAttribute("mensaje", e.getMessage());
            mostrar(req, resp, "formulario");
        } catch (SQLException e) {
            log("Error al guardar el cliente", e);
            redirigir(req, resp, "No se pudo guardar en la base de datos. Intente de nuevo.", true);
        }
    }

    private Cliente leerFormulario(HttpServletRequest req) {
        Cliente c = leerFormularioSinValidar(req);
        if (c.getCupo() == null) {
            throw new DatoInvalidoException("Escriba el cupo con números, sin puntos ni signos.");
        }
        return c;
    }

    private Cliente leerFormularioSinValidar(HttpServletRequest req) {
        Cliente c = new Cliente();
        String id = req.getParameter("idCliente");
        c.setIdCliente(id == null || id.isBlank() ? null : Integer.valueOf(id));
        c.setNombre(valor(req.getParameter("nombre"), ""));
        c.setApodo(req.getParameter("apodo"));
        c.setTelefono(req.getParameter("telefono"));
        c.setDireccion(req.getParameter("direccion"));
        try {
            c.setCupo(new BigDecimal(valor(req.getParameter("cupo"), "").trim()));
        } catch (NumberFormatException e) {
            c.setCupo(null);
        }
        return c;
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse resp, String vista) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/vistas/" + vista + ".jsp").forward(req, resp);
    }

    private void redirigir(HttpServletRequest req, HttpServletResponse resp, String mensaje, boolean error) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/clientes?mensaje=" + java.net.URLEncoder.encode(mensaje, java.nio.charset.StandardCharsets.UTF_8)
                + (error ? "&error=1" : ""));
    }

    private static String valor(String texto, String porDefecto) {
        return texto == null || texto.isBlank() ? porDefecto : texto;
    }
}
