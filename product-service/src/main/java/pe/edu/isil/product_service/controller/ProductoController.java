
package pe.edu.isil.product_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import pe.edu.isil.product_service.entity.Producto;
import pe.edu.isil.product_service.service.ProductoService;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // GET: Listar productos
    @GetMapping
    public List<Producto> listar() {
        return productoService.listar();
    }

    // GET: Buscar producto por ID
    @GetMapping("/{id}")
    public Producto buscarPorId(@PathVariable Integer id) {
        return productoService.buscarPorId(id);
    }

    // POST: Registrar producto
    @PostMapping
    public ResponseEntity<Producto> registrar(
            @Valid @RequestBody Producto producto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productoService.registrar(producto));
    }

    // PUT: Actualizar producto
    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody Producto producto) {

        return ResponseEntity.ok(
                productoService.actualizar(id, producto));
    }

    // DELETE: Eliminar producto
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {

        productoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
