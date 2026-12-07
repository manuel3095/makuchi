package co.makuchi.api.repository;

import co.makuchi.api.model.EstadoFiado;
import co.makuchi.api.model.Fiado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Acceso a los fiados. */
@Repository
public interface FiadoRepository extends JpaRepository<Fiado, Integer> {

    List<Fiado> findByEstadoOrderByFechaAsc(EstadoFiado estado);

    List<Fiado> findByClienteIdClienteAndEstadoOrderByFechaAsc(Integer idCliente, EstadoFiado estado);

    long countByEstado(EstadoFiado estado);
}
