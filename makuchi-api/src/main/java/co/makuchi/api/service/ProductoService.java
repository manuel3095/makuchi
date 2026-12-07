package co.makuchi.api.service;

import co.makuchi.api.dto.CategoriaResponse;
import co.makuchi.api.dto.ProductoResponse;
import co.makuchi.api.exception.RecursoNoEncontradoException;
import co.makuchi.api.model.Producto;
import co.makuchi.api.repository.CategoriaRepository;
import co.makuchi.api.repository.ProductoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Consulta de productos y categorías (RF03.4, RF04.5). */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    /** Lista los productos activos; si q tiene texto, filtra por nombre o código de barras. */
    @Transactional(readOnly = true)
    public List<ProductoResponse> buscar(String q) {
        String filtro = (q == null || q.isBlank()) ? null : q.trim();
        return productoRepository.buscarActivos(filtro).stream().map(ProductoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> categorias() {
        return categoriaRepository.findAllByOrderByNombreAsc().stream()
                .map(c -> new CategoriaResponse(c.getIdCategoria(), c.getNombre())).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> enExistenciaMinima() {
        return productoRepository.buscarEnMinimo().stream().map(ProductoResponse::de).toList();
    }

    /** Busca un producto activo o lanza 404. */
    Producto buscarEntidad(Integer idProducto) {
        return productoRepository.findById(idProducto).filter(Producto::getActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("El producto " + idProducto + " no existe o está inactivo."));
    }
}
