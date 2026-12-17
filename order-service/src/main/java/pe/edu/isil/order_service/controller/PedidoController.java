
package pe.edu.isil.order_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import pe.edu.isil.order_service.entity.Pedido;
import pe.edu.isil.order_service.service.PedidoService;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // GET: Listar pedidos
    @GetMapping
    public List<Pedido> listar() {
        return pedidoService.listar();
    }

    // GET: Buscar pedido por ID
    @GetMapping("/{id}")
    public Pedido buscarPorId(@PathVariable Integer id) {
        return pedidoService.buscarPorId(id);
    }

    // GET: Listar pedidos de un cliente
    @GetMapping("/cliente/{clienteId}")
    public List<Pedido> buscarPorCliente(
            @PathVariable Integer clienteId) {

        return pedidoService.buscarPorCliente(clienteId);
    }

    // POST: Registrar pedido
    @PostMapping
    public ResponseEntity<Pedido> registrar(
            @Valid @RequestBody Pedido pedido) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoService.registrar(pedido));
    }

    // PUT: Actualizar pedido
    @PutMapping("/{id}")
    public ResponseEntity<Pedido> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody Pedido pedido) {

        return ResponseEntity.ok(
                pedidoService.actualizar(id, pedido));
    }

    // DELETE: Eliminar pedido
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {

        pedidoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
