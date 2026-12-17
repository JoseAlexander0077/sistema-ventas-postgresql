
package pe.edu.isil.client_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import pe.edu.isil.client_service.entity.Cliente;
import pe.edu.isil.client_service.service.ClienteService;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // GET: Listar clientes
    @GetMapping
    public List<Cliente> listar() {
        return clienteService.listar();
    }

    // GET: Buscar cliente por ID
    @GetMapping("/{id}")
    public Cliente buscarPorId(@PathVariable Integer id) {
        return clienteService.buscarPorId(id);
    }

    // POST: Registrar cliente
    @PostMapping
    public ResponseEntity<Cliente> registrar(
            @Valid @RequestBody Cliente cliente) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clienteService.registrar(cliente));
    }

    // PUT: Actualizar cliente
    @PutMapping("/{id}")
    public ResponseEntity<Cliente> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody Cliente cliente) {

        return ResponseEntity.ok(
                clienteService.actualizar(id, cliente));
    }

    // DELETE: Eliminar cliente
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {

        clienteService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
