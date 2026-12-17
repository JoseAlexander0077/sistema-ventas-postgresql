# sistema-ventas-postgresql
Caso 2 - Sistema de ventas con PostgreSQL - Integración de Aplicaciones

## Arquitectura de Microservicios

| Servicio | Puerto | Rutas a través del API Gateway |
| :--- | :--- | :--- |
| `api-gateway` | `8080` | Punto de entrada único (`http://localhost:8080`) |
| `client-service` | `8081` | `/api/clientes/**` |
| `product-service` | `8082` | `/api/productos/**` |
| `order-service` | `8083` | `/api/pedidos/**`, `/api/pedido-detalles/**` |

## Base de datos (PostgreSQL)

**Opción A (PostgreSQL local):**
1. Crear la base de datos `sistema_ventas` en PostgreSQL (`localhost:5432`, usuario `postgres`).
2. Ejecutar el script `database/schema.sql`.
3. Configurar `DB_PASSWORD` (si no se define, usa `postgres` por defecto):
   ```powershell
   $env:DB_PASSWORD="tu_password"
   ```

**Opción B (Docker):**
```powershell
docker compose up -d
```

## Cómo ejecutar todos los servicios

**Inicio rápido (un solo comando):**
```powershell
.\start-all.ps1 -DbPassword "tu_password"
```

**O manualmente en terminales separadas:**

```powershell
# 1. Client Service (8081)
mvn -f client-service/pom.xml spring-boot:run

# 2. Product Service (8082)
mvn -f product-service/pom.xml spring-boot:run

# 3. Order Service (8083)
mvn -f order-service/pom.xml spring-boot:run

# 4. API Gateway (8080)
mvn -f api-gateway/pom.xml spring-boot:run
```

## Pruebas CRUD en Postman

Importa la colección `postman/Caso2-SistemaVentas-PostgreSQL.postman_collection.json` en Postman. Todas las peticiones apuntan al API Gateway (`http://localhost:8080`) e incluyen pruebas automáticas (`Tests`) para CRUD completo de:
- `Clientes` (`/api/clientes`)
- `Productos` (`/api/productos`)
- `Pedidos` (`/api/pedidos`)
- `Pedido Detalles` (`/api/pedido-detalles`)

También puedes ejecutar la verificación automatizada desde PowerShell:
```powershell
.\verify-crud.ps1
```
