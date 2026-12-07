package co.makuchi.api.repository;

import co.makuchi.api.model.EstadoRegistro;
import co.makuchi.api.model.PagoVenta;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Acceso a los pagos de las ventas. */
@Repository
public interface PagoVentaRepository extends JpaRepository<PagoVenta, Integer> {

    /** Pagos de las ventas vigentes registradas entre dos fechas. */
    @Query("SELECT p FROM PagoVenta p WHERE p.venta.estado = :estado AND p.venta.fecha BETWEEN :desde AND :hasta")
    List<PagoVenta> buscarPorPeriodo(@Param("estado") EstadoRegistro estado, @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta);
}
