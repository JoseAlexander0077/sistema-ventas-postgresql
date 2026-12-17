
package pe.edu.isil.product_service.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.isil.product_service.entity.Producto;
import pe.edu.isil.product_service.repository.ProductoRepository;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    // Listar productos
    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    // Buscar producto por ID
    public Producto buscarPorId(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    // Registrar producto
    public Producto registrar(Producto producto) {

        producto.setId(null);
        producto.setFechaCreacion(null);

        return productoRepository.save(producto);
    }

    // Actualizar producto
    public Producto actualizar(Integer id, Producto producto) {

        Producto existente = buscarPorId(id);

        existente.setNombre(producto.getNombre());
        existente.setDescripcion(producto.getDescripcion());
        existente.setPrecio(producto.getPrecio());
        existente.setStock(producto.getStock());

        return productoRepository.save(existente);
    }

    // Eliminar producto
    public void eliminar(Integer id) {

        Producto producto = buscarPorId(id);

        try {
            productoRepository.delete(producto);
            productoRepository.flush();
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar un producto asociado a un pedido");
        }
    }
}
