package co.makuchi.api.repository;

import co.makuchi.api.model.Cliente;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Acceso a los clientes. */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    /** Busca clientes activos por nombre o apodo (sin distinguir mayúsculas). */
    @Query("SELECT c FROM Cliente c WHERE c.activo = true AND (:q IS NULL OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :q, '%'))"
            + " OR LOWER(c.apodo) LIKE LOWER(CONCAT('%', :q, '%'))) ORDER BY c.nombre")
    List<Cliente> buscarActivos(@Param("q") String q);

    boolean existsByTelefono(String telefono);

    boolean existsByTelefonoAndIdClienteNot(String telefono, Integer idCliente);

    /** Suma de los saldos de los clientes activos (cartera). */
    @Query("SELECT COALESCE(SUM(c.saldo), 0) FROM Cliente c WHERE c.activo = true")
    BigDecimal sumarCartera();
}
