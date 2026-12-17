
package pe.edu.isil.client_service.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.isil.client_service.entity.Cliente;
import pe.edu.isil.client_service.repository.ClienteRepository;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    // Listar todos los clientes
    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    // Buscar cliente por ID
    public Cliente buscarPorId(Integer id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cliente no encontrado"));
    }

    // Registrar un cliente
    public Cliente registrar(Cliente cliente) {

        if (clienteRepository.existsByEmail(cliente.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        cliente.setId(null);
        cliente.setFechaRegistro(null);

        return clienteRepository.save(cliente);
    }

    // Actualizar un cliente
    public Cliente actualizar(Integer id, Cliente cliente) {

        Cliente existente = buscarPorId(id);

        if (clienteRepository.existsByEmailAndIdNot(cliente.getEmail(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        existente.setNombre(cliente.getNombre());
        existente.setEmail(cliente.getEmail());
        existente.setTelefono(cliente.getTelefono());
        existente.setDireccion(cliente.getDireccion());

        return clienteRepository.save(existente);
    }

    // Eliminar un cliente
    public void eliminar(Integer id) {

        Cliente cliente = buscarPorId(id);

        clienteRepository.delete(cliente);
    }
}
