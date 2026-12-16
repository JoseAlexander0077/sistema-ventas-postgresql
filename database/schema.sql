-- =========================================
-- SISTEMA DE VENTAS - PostgreSQL
-- Caso 2: Integración de Aplicaciones (SRM)
-- =========================================

-- Tabla: clientes
CREATE TABLE clientes (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    telefono VARCHAR(20),
    direccion VARCHAR(200),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla: productos
CREATE TABLE productos (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    precio NUMERIC(10,2) NOT NULL CHECK (precio >= 0),
    stock INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla: pedidos
CREATE TABLE pedidos (
    id SERIAL PRIMARY KEY,
    cliente_id INTEGER NOT NULL REFERENCES clientes(id) ON DELETE CASCADE,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(20) NOT NULL DEFAULT 'pendiente'
        CHECK (estado IN ('pendiente', 'procesando', 'enviado',
                          'entregado', 'cancelado')),
    total NUMERIC(10,2) NOT NULL DEFAULT 0
);

-- Tabla: pedido_detalle (detalle de productos por pedido)
CREATE TABLE pedido_detalle (
    id SERIAL PRIMARY KEY,
    pedido_id INTEGER NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
    producto_id INTEGER NOT NULL REFERENCES productos(id),
    cantidad INTEGER NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(10,2) NOT NULL
);

-- =========================================
-- DATOS DE PRUEBA
-- =========================================

INSERT INTO clientes (nombre, email, telefono, direccion) VALUES
('Juan Pérez', 'juan.perez@email.com', '987654321', 'Av. Arequipa 123, Lima'),
('María García', 'maria.garcia@email.com', '987654322', 'Jr. Lampa 456, Lima'),
('Carlos López', 'carlos.lopez@email.com', '987654323', 'Av. Brasil 789, Lima'),
('Ana Torres', 'ana.torres@email.com', '987654324', 'Calle Las Flores 321, Lima'),
('Luis Ramírez', 'luis.ramirez@email.com', '987654325', 'Av. Javier Prado 654, Lima');

INSERT INTO productos (nombre, descripcion, precio, stock) VALUES
('Laptop HP 15', 'Laptop 8GB RAM, 256GB SSD', 2499.90, 15),
('Mouse Logitech', 'Mouse inalámbrico', 59.90, 50),
('Teclado Mecánico', 'Teclado RGB retroiluminado', 189.90, 30),
('Monitor LG 24"', 'Monitor Full HD 24 pulgadas', 699.00, 20),
('Audífonos Sony', 'Audífonos inalámbricos con cancelación de ruido', 349.90, 25),
('Webcam Logitech', 'Webcam Full HD 1080p', 129.90, 40),
('Disco Duro Externo 1TB', 'Disco duro portátil USB 3.0', 219.90, 18),
('Silla Ergonómica', 'Silla de oficina ajustable', 599.00, 10);

-- El total de cada pedido es la suma de cantidad x precio_unitario de su detalle
INSERT INTO pedidos (cliente_id, estado, total) VALUES
(1, 'entregado', 2559.80),
(2, 'procesando', 249.70),
(3, 'pendiente', 699.00),
(4, 'enviado', 599.60),
(5, 'entregado', 189.90);

INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario) VALUES
(1, 1, 1, 2499.90),
(1, 2, 1, 59.90),
(2, 6, 1, 129.90),
(2, 2, 2, 59.90),
(3, 4, 1, 699.00),
(4, 5, 1, 349.90),
(4, 2, 2, 59.90),
(4, 6, 1, 129.90),
(5, 3, 1, 189.90);
