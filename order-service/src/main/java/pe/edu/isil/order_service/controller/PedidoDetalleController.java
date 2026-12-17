
package pe.edu.isil.order_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import pe.edu.isil.order_service.entity.PedidoDetalle;
import pe.edu.isil.order_service.service.PedidoDetalleService;

@RestController
@RequestMapping("/api/pedido-detalles")
public class PedidoDetalleController {

    private final PedidoDetalleService detalleService;

    public PedidoDetalleController(
            PedidoDetalleService detalleService) {

        this.detalleService = detalleService;
    }

    // GET: Listar detalles
    @GetMapping
    public List<PedidoDetalle> listar() {
        return detalleService.listar();
    }

    // GET: Buscar detalle por ID
    @GetMapping("/{id}")
    public PedidoDetalle buscarPorId(@PathVariable Integer id) {
        return detalleService.buscarPorId(id);
    }

    // GET: Listar detalles de un pedido
    @GetMapping("/pedido/{pedidoId}")
    public List<PedidoDetalle> buscarPorPedido(
            @PathVariable Integer pedidoId) {

        return detalleService.buscarPorPedido(pedidoId);
    }

    // POST: Registrar detalle
    @PostMapping
    public ResponseEntity<PedidoDetalle> registrar(
            @Valid @RequestBody PedidoDetalle detalle) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(detalleService.registrar(detalle));
    }

    // PUT: Actualizar detalle
    @PutMapping("/{id}")
    public ResponseEntity<PedidoDetalle> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody PedidoDetalle detalle) {

        return ResponseEntity.ok(
                detalleService.actualizar(id, detalle));
    }

    // DELETE: Eliminar detalle
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {

        detalleService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
