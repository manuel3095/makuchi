package co.makuchi.api.controller;

import co.makuchi.api.dto.CategoriaResponse;
import co.makuchi.api.dto.ProductoResponse;
import co.makuchi.api.service.ProductoService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Servicio web de consulta de productos y categorías. */
@RestController
@RequestMapping("/api")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping("/productos")
    public List<ProductoResponse> listar(@RequestParam(required = false) String q) {
        return productoService.buscar(q);
    }

    @GetMapping("/categorias")
    public List<CategoriaResponse> categorias() {
        return productoService.categorias();
    }
}
