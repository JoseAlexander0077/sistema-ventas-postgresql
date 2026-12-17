
package pe.edu.isil.order_service.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.isil.order_service.entity.Pedido;
import pe.edu.isil.order_service.repository.PedidoRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    // Listar pedidos
    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    // Buscar pedido por ID
    public Pedido buscarPorId(Integer id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }

    // Listar pedidos de un cliente
    public List<Pedido> buscarPorCliente(Integer clienteId) {
        return pedidoRepository.findByClienteId(clienteId);
    }

    // Registrar pedido
    public Pedido registrar(Pedido pedido) {

        pedido.setId(null);
        pedido.setFecha(null);

        try {
            return pedidoRepository.saveAndFlush(pedido);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cliente inexistente o datos del pedido inválidos");
        }
    }

    // Actualizar pedido
    public Pedido actualizar(Integer id, Pedido pedido) {

        Pedido existente = buscarPorId(id);

        existente.setClienteId(pedido.getClienteId());
        existente.setEstado(pedido.getEstado());
        existente.setTotal(pedido.getTotal());

        try {
            return pedidoRepository.saveAndFlush(existente);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cliente inexistente o datos del pedido inválidos");
        }
    }

    // Eliminar pedido
    public void eliminar(Integer id) {

        Pedido pedido = buscarPorId(id);

        pedidoRepository.delete(pedido);
    }
}
