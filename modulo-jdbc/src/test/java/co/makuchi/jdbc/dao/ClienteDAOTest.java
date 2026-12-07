package co.makuchi.jdbc.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.makuchi.jdbc.modelo.Cliente;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Pruebas del CRUD de clientes contra la base de datos makuchi con los datos de prueba. */
class ClienteDAOTest {

    private final ClienteDAO dao = new ClienteDAO();

    @Test
    @DisplayName("Valida nombre, celular y cupo antes de ir a la base de datos")
    void validaDatos() {
        assertThrows(DatoInvalidoException.class, () -> ClienteDAO.validar(new Cliente("", null, null, null, BigDecimal.TEN)));
        assertThrows(DatoInvalidoException.class, () -> ClienteDAO.validar(new Cliente("Ana 2", null, null, null, BigDecimal.TEN)));
        assertThrows(DatoInvalidoException.class, () -> ClienteDAO.validar(new Cliente("Ana", null, "2005550000", null, BigDecimal.TEN)));
        assertThrows(DatoInvalidoException.class, () -> ClienteDAO.validar(new Cliente("Ana", null, null, null, new BigDecimal("-1"))));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "MAKUCHI_IT", matches = "true")
    @DisplayName("Inserta, consulta, actualiza y elimina un cliente")
    void crudCompleto() throws Exception {
        Cliente c = new Cliente("Prueba Jdbc", "Tester", "3209990001", "Calle 1", new BigDecimal("50000"));
        int id = dao.insertar(c);
        assertEquals("Prueba Jdbc", dao.consultarPorId(id).orElseThrow().getNombre());
        assertTrue(dao.consultar("jdbc").stream().anyMatch(x -> x.getIdCliente() == id));

        c.setCupo(new BigDecimal("70000"));
        assertTrue(dao.actualizar(c));
        assertEquals(0, new BigDecimal("70000").compareTo(dao.consultarPorId(id).orElseThrow().getCupo()));

        assertTrue(dao.eliminar(id));
        assertFalse(dao.consultarPorId(id).isPresent());
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "MAKUCHI_IT", matches = "true")
    @DisplayName("Rechaza celular repetido, cupo menor que el saldo y eliminar un cliente con movimientos")
    void reglas() {
        assertThrows(DatoInvalidoException.class,
                () -> dao.insertar(new Cliente("Otra Rosa", null, "3005550000", null, BigDecimal.TEN)));
        Cliente rosa = assertDoesNotThrowConsulta(1);
        rosa.setCupo(BigDecimal.ONE);
        assertThrows(DatoInvalidoException.class, () -> dao.actualizar(rosa));
        assertThrows(DatoInvalidoException.class, () -> dao.eliminar(1));
    }

    private Cliente assertDoesNotThrowConsulta(int id) {
        try {
            return dao.consultarPorId(id).orElseThrow();
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }
}
