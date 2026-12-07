package co.makuchi.api.repository;

import co.makuchi.api.model.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Acceso a los productos. */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    /** Busca productos activos por nombre o por el inicio del código de barras. */
    @Query("SELECT p FROM Producto p WHERE p.activo = true AND (:q IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :q, '%'))"
            + " OR p.codigoBarras LIKE CONCAT(:q, '%')) ORDER BY p.nombre")
    List<Producto> buscarActivos(@Param("q") String q);

    /** Productos activos cuya existencia está en el mínimo o por debajo (RF04.5). */
    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.existencia <= p.existenciaMinima ORDER BY p.nombre")
    List<Producto> buscarEnMinimo();
}
