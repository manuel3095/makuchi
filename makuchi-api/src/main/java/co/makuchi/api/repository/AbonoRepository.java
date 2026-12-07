package co.makuchi.api.repository;

import co.makuchi.api.model.Abono;
import co.makuchi.api.model.EstadoRegistro;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Acceso a los abonos. */
@Repository
public interface AbonoRepository extends JpaRepository<Abono, Integer> {

    List<Abono> findByClienteIdClienteAndEstadoOrderByFechaAsc(Integer idCliente, EstadoRegistro estado);
}
