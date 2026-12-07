package co.makuchi.api.dto;

import co.makuchi.api.model.Cliente;
import java.math.BigDecimal;

/** Cliente con el cupo disponible calculado. */
public record ClienteResponse(Integer idCliente, String nombre, String apodo, String telefono, String direccion,
        BigDecimal cupo, BigDecimal saldo, BigDecimal disponible, Boolean activo) {

    public static ClienteResponse de(Cliente c) {
        return new ClienteResponse(c.getIdCliente(), c.getNombre(), c.getApodo(), c.getTelefono(), c.getDireccion(),
                c.getCupo(), c.getSaldo(), c.getCupo().subtract(c.getSaldo()), c.getActivo());
    }
}
