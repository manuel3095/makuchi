package co.makuchi.jdbc.dao;

import co.makuchi.jdbc.conexion.ConexionBD;
import co.makuchi.jdbc.modelo.Cliente;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones CRUD de la tabla cliente con JDBC: insertar, consultar, actualizar y eliminar. Todas las sentencias
 * usan PreparedStatement para evitar la inyección de SQL.
 */
public class ClienteDAO {

    private static final String COLUMNAS = "id_cliente, nombre, apodo, telefono, direccion, cupo, saldo, activo";

    /**
     * Inserta un cliente nuevo con saldo cero.
     *
     * @param cliente datos del cliente
     * @return id generado
     * @throws DatoInvalidoException si los datos no cumplen las validaciones o el celular ya existe
     */
    public int insertar(Cliente cliente) throws SQLException {
        validar(cliente);
        String sql = "INSERT INTO cliente (nombre, apodo, telefono, direccion, cupo) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignarDatos(ps, cliente);
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                llaves.next();
                cliente.setIdCliente(llaves.getInt(1));
                return cliente.getIdCliente();
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatoInvalidoException("Ya existe un cliente con el celular " + cliente.getTelefono() + ".");
        }
    }

    /** Consulta un cliente por su id. */
    public Optional<Cliente> consultarPorId(int idCliente) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM cliente WHERE id_cliente = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        }
    }

    /**
     * Lista los clientes activos cuyo nombre o apodo contiene el texto; con texto vacío los lista todos.
     */
    public List<Cliente> consultar(String texto) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM cliente WHERE activo = 1 AND (nombre LIKE ? OR apodo LIKE ?) ORDER BY nombre";
        String patron = "%" + (texto == null ? "" : texto.trim()) + "%";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clientes.add(leer(rs));
                }
            }
        }
        return clientes;
    }

    /**
     * Actualiza los datos y el cupo de un cliente.
     *
     * @return true si se actualizó una fila
     * @throws DatoInvalidoException si el cupo queda menor que el saldo o el celular pertenece a otro cliente
     */
    public boolean actualizar(Cliente cliente) throws SQLException {
        validar(cliente);
        String sql = "UPDATE cliente SET nombre = ?, apodo = ?, telefono = ?, direccion = ?, cupo = ? WHERE id_cliente = ? AND saldo <= ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            asignarDatos(ps, cliente);
            ps.setInt(6, cliente.getIdCliente());
            ps.setBigDecimal(7, cliente.getCupo());
            int filas = ps.executeUpdate();
            if (filas == 0 && consultarPorId(cliente.getIdCliente()).isPresent()) {
                throw new DatoInvalidoException("El cupo no puede ser menor que el saldo actual del cliente.");
            }
            return filas == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatoInvalidoException("Ya existe otro cliente con el celular " + cliente.getTelefono() + ".");
        }
    }

    /**
     * Elimina un cliente que no tiene fiados ni abonos. Si tiene movimientos, la base de datos lo impide
     * (ON DELETE RESTRICT) y se informa que debe desactivarse.
     *
     * @return true si se eliminó una fila
     */
    public boolean eliminar(int idCliente) throws SQLException {
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement("DELETE FROM cliente WHERE id_cliente = ?")) {
            ps.setInt(1, idCliente);
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatoInvalidoException("El cliente tiene fiados o abonos registrados; no se puede eliminar, solo desactivar.");
        }
    }

    /**
     * Desactiva un cliente sin deuda (borrado lógico que conserva el historial).
     *
     * @return true si se desactivó
     */
    public boolean desactivar(int idCliente) throws SQLException {
        try (Connection con = ConexionBD.obtener();
                PreparedStatement ps = con.prepareStatement("UPDATE cliente SET activo = 0 WHERE id_cliente = ? AND saldo = 0")) {
            ps.setInt(1, idCliente);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        }
        if (consultarPorId(idCliente).isPresent()) {
            throw new DatoInvalidoException("No se puede desactivar un cliente con saldo pendiente.");
        }
        return false;
    }

    /** Validaciones de los datos del cliente (las mismas del front-end y de la API). */
    static void validar(Cliente c) {
        if (c.getNombre() == null || c.getNombre().isBlank()) {
            throw new DatoInvalidoException("Escriba el nombre.");
        }
        if (c.getNombre().trim().length() > 100 || !c.getNombre().trim().matches("[A-Za-zÁÉÍÓÚÜÑáéíóúüñ .'-]+")) {
            throw new DatoInvalidoException("El nombre solo puede tener letras y espacios (máximo 100).");
        }
        if (c.getTelefono() != null && !c.getTelefono().isBlank() && !c.getTelefono().trim().matches("3\\d{9}")) {
            throw new DatoInvalidoException("Escriba un celular de 10 dígitos que empiece por 3.");
        }
        if (c.getCupo() == null || c.getCupo().signum() < 0 || c.getCupo().compareTo(new BigDecimal("10000000")) > 0) {
            throw new DatoInvalidoException("El cupo debe estar entre $ 0 y $ 10.000.000.");
        }
    }

    private static void asignarDatos(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getNombre().trim());
        texto(ps, 2, c.getApodo());
        texto(ps, 3, c.getTelefono());
        texto(ps, 4, c.getDireccion());
        ps.setBigDecimal(5, c.getCupo());
    }

    private static void texto(PreparedStatement ps, int posicion, String valor) throws SQLException {
        if (valor == null || valor.isBlank()) {
            ps.setNull(posicion, Types.VARCHAR);
        } else {
            ps.setString(posicion, valor.trim());
        }
    }

    private static Cliente leer(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setNombre(rs.getString("nombre"));
        c.setApodo(rs.getString("apodo"));
        c.setTelefono(rs.getString("telefono"));
        c.setDireccion(rs.getString("direccion"));
        c.setCupo(rs.getBigDecimal("cupo"));
        c.setSaldo(rs.getBigDecimal("saldo"));
        c.setActivo(rs.getBoolean("activo"));
        return c;
    }
}
