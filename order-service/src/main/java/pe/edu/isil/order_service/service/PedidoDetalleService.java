
package pe.edu.isil.order_service.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.isil.order_service.entity.PedidoDetalle;
import pe.edu.isil.order_service.repository.PedidoDetalleRepository;
import pe.edu.isil.order_service.repository.PedidoRepository;

@Service
public class PedidoDetalleService {

    private final PedidoDetalleRepository detalleRepository;
    private final PedidoRepository pedidoRepository;

    public PedidoDetalleService(
            PedidoDetalleRepository detalleRepository,
            PedidoRepository pedidoRepository) {

        this.detalleRepository = detalleRepository;
        this.pedidoRepository = pedidoRepository;
    }

    // Listar detalles
    public List<PedidoDetalle> listar() {
        return detalleRepository.findAll();
    }

    // Buscar detalle por ID
    public PedidoDetalle buscarPorId(Integer id) {
        return detalleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Detalle no encontrado"));
    }

    // Listar detalles de un pedido
    public List<PedidoDetalle> buscarPorPedido(Integer pedidoId) {

        validarPedido(pedidoId);

        return detalleRepository.findByPedidoId(pedidoId);
    }

    // Registrar detalle
    public PedidoDetalle registrar(PedidoDetalle detalle) {

        validarPedido(detalle.getPedidoId());

        detalle.setId(null);

        try {
            return detalleRepository.saveAndFlush(detalle);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pedido, producto o datos del detalle inválidos");
        }
    }

    // Actualizar detalle
    public PedidoDetalle actualizar(Integer id, PedidoDetalle detalle) {

        PedidoDetalle existente = buscarPorId(id);

        validarPedido(detalle.getPedidoId());

        existente.setPedidoId(detalle.getPedidoId());
        existente.setProductoId(detalle.getProductoId());
        existente.setCantidad(detalle.getCantidad());
        existente.setPrecioUnitario(detalle.getPrecioUnitario());

        try {
            return detalleRepository.saveAndFlush(existente);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pedido, producto o datos del detalle inválidos");
        }
    }

    // Eliminar detalle
    public void eliminar(Integer id) {

        PedidoDetalle detalle = buscarPorId(id);

        detalleRepository.delete(detalle);
    }

    // Validar existencia del pedido
    private void validarPedido(Integer pedidoId) {

        if (!pedidoRepository.existsById(pedidoId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Pedido no encontrado");
        }
    }
}
