package co.makuchi.jdbc;

import co.makuchi.jdbc.dao.ClienteDAO;
import co.makuchi.jdbc.dao.DatoInvalidoException;
import co.makuchi.jdbc.modelo.Cliente;
import java.math.BigDecimal;

/**
 * Ejecuta en orden las cuatro operaciones del CRUD de clientes y muestra el resultado en la consola.
 */
public class DemostracionCrud {

    public static void main(String[] args) throws Exception {
        ClienteDAO dao = new ClienteDAO();

        System.out.println("1. INSERTAR");
        Cliente nuevo = new Cliente("Carmen Ríos", "La del 20", "3025550002", "Calle 20", new BigDecimal("80000"));
        int id = dao.insertar(nuevo);
        System.out.println("   Cliente insertado con id " + id);

        System.out.println("2. CONSULTAR");
        System.out.println("   Por id: " + dao.consultarPorId(id).orElseThrow());
        System.out.println("   Lista de clientes activos:");
        dao.consultar("").forEach(c -> System.out.println("   " + c));

        System.out.println("3. ACTUALIZAR (cupo 80.000 -> 120.000)");
        nuevo.setCupo(new BigDecimal("120000"));
        dao.actualizar(nuevo);
        System.out.println("   " + dao.consultarPorId(id).orElseThrow());

        System.out.println("   Validación: celular inválido");
        try {
            dao.insertar(new Cliente("Pedro Díaz", null, "12345", null, new BigDecimal("1000")));
        } catch (DatoInvalidoException e) {
            System.out.println("   Rechazado: " + e.getMessage());
        }

        System.out.println("4. ELIMINAR");
        System.out.println("   Cliente " + id + " eliminado: " + dao.eliminar(id));
        System.out.println("   Consulta después de eliminar: " + dao.consultarPorId(id).map(Cliente::toString).orElse("no existe"));
        try {
            dao.eliminar(1);
        } catch (DatoInvalidoException e) {
            System.out.println("   Cliente 1: " + e.getMessage());
        }
    }
}
