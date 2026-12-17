package pe.edu.isil.api_gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiGatewayRoutingTest {

    @LocalServerPort
    private int gatewayPort;

    private static HttpServer clientMock;
    private static HttpServer productMock;
    private static HttpServer orderMock;

    private final RestClient restClient = RestClient.create();

    @DynamicPropertySource
    static void registerBackendUrls(DynamicPropertyRegistry registry) throws IOException {
        clientMock = createMockServer("client-service");
        productMock = createMockServer("product-service");
        orderMock = createMockServer("order-service");

        registry.add("CLIENT_SERVICE_URL", () -> "http://localhost:" + clientMock.getAddress().getPort());
        registry.add("PRODUCT_SERVICE_URL", () -> "http://localhost:" + productMock.getAddress().getPort());
        registry.add("ORDER_SERVICE_URL", () -> "http://localhost:" + orderMock.getAddress().getPort());
    }

    @AfterAll
    static void stopMockBackends() {
        if (clientMock != null) clientMock.stop(0);
        if (productMock != null) productMock.stop(0);
        if (orderMock != null) orderMock.stop(0);
    }

    private static HttpServer createMockServer(String serviceName) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/", exchange -> {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String json = String.format(
                    "{\"service\":\"%s\",\"method\":\"%s\",\"path\":\"%s\"}",
                    serviceName, method, path);
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            int status = "POST".equals(method) ? 201 : ("DELETE".equals(method) ? 204 : 200);
            if (status == 204) {
                exchange.sendResponseHeaders(204, -1);
            } else {
                exchange.sendResponseHeaders(status, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            }
            exchange.close();
        });
        server.start();
        return server;
    }

    @Test
    void routesClientesCrudToClientService() {
        String base = "http://localhost:" + gatewayPort + "/api/clientes";
        assertThat(restClient.get().uri(base).retrieve().body(String.class))
                .contains("client-service", "GET", "/api/clientes");
        assertThat(restClient.get().uri(base + "/1").retrieve().body(String.class))
                .contains("client-service", "GET", "/api/clientes/1");

        ResponseEntity<String> post = restClient.post().uri(base)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"nombre\":\"Test\"}")
                .retrieve().toEntity(String.class);
        assertThat(post.getStatusCode().value()).isEqualTo(201);
        assertThat(post.getBody()).contains("client-service", "POST");

        ResponseEntity<String> put = restClient.put().uri(base + "/1")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"nombre\":\"Upd\"}")
                .retrieve().toEntity(String.class);
        assertThat(put.getStatusCode().value()).isEqualTo(200);
        assertThat(put.getBody()).contains("client-service", "PUT");

        ResponseEntity<Void> del = restClient.delete().uri(base + "/1")
                .retrieve().toBodilessEntity();
        assertThat(del.getStatusCode().value()).isEqualTo(204);
    }

    @Test
    void routesProductosCrudToProductService() {
        String base = "http://localhost:" + gatewayPort + "/api/productos";
        assertThat(restClient.get().uri(base).retrieve().body(String.class))
                .contains("product-service", "GET", "/api/productos");
        assertThat(restClient.get().uri(base + "/1").retrieve().body(String.class))
                .contains("product-service", "GET", "/api/productos/1");
    }

    @Test
    void routesPedidosAndDetallesToOrderService() {
        String pedidos = "http://localhost:" + gatewayPort + "/api/pedidos";
        String detalles = "http://localhost:" + gatewayPort + "/api/pedido-detalles";
        assertThat(restClient.get().uri(pedidos).retrieve().body(String.class))
                .contains("order-service", "GET", "/api/pedidos");
        assertThat(restClient.get().uri(pedidos + "/cliente/1").retrieve().body(String.class))
                .contains("order-service", "GET", "/api/pedidos/cliente/1");
        assertThat(restClient.get().uri(detalles).retrieve().body(String.class))
                .contains("order-service", "GET", "/api/pedido-detalles");
        assertThat(restClient.get().uri(detalles + "/pedido/1").retrieve().body(String.class))
                .contains("order-service", "GET", "/api/pedido-detalles/pedido/1");
    }

    @Test
    void actuatorHealthIsUp() {
        String health = restClient.get()
                .uri("http://localhost:" + gatewayPort + "/actuator/health")
                .retrieve().body(String.class);
        assertThat(health).contains("\"status\":\"UP\"");
    }
}
