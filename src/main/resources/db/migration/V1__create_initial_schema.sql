
-- ==========================================
-- 1. CATEGORIAS
-- ==========================================

CREATE TABLE categorias (
                            id UUID PRIMARY KEY,
                            nombre VARCHAR(100) NOT NULL UNIQUE
);

-- ==========================================
-- 2. MARCAS
-- ==========================================

CREATE TABLE marcas (
                        id UUID PRIMARY KEY,
                        nombre VARCHAR(100) NOT NULL UNIQUE
);

-- ==========================================
-- 3. PRODUCTOS
-- ==========================================

CREATE TABLE productos (
                           id UUID PRIMARY KEY,
                           sku VARCHAR(50) NOT NULL UNIQUE,
                           nombre VARCHAR(150) NOT NULL,
                           descripcion TEXT,
                           precio NUMERIC(12, 2) NOT NULL,
                           stock INTEGER NOT NULL DEFAULT 0,
                           imagen_url VARCHAR(500),
                           especificaciones JSONB,

                           categoria_id UUID NOT NULL,
                           marca_id UUID NOT NULL,

                           CONSTRAINT chk_producto_precio
                               CHECK (precio >= 0),

                           CONSTRAINT chk_producto_stock
                               CHECK (stock >= 0),

                           CONSTRAINT fk_producto_categoria
                               FOREIGN KEY (categoria_id)
                                   REFERENCES categorias(id),

                           CONSTRAINT fk_producto_marca
                               FOREIGN KEY (marca_id)
                                   REFERENCES marcas(id)
);

-- ==========================================
-- 4. PEDIDOS
-- ==========================================

CREATE TABLE pedidos (
                         id UUID PRIMARY KEY,
                         referencia VARCHAR(50) NOT NULL UNIQUE,
                         cliente_nombre VARCHAR(150) NOT NULL,
                         cliente_email VARCHAR(150) NOT NULL,
                         cliente_telefono VARCHAR(30) NOT NULL,
                         direccion_envio VARCHAR(250) NOT NULL,
                         ciudad VARCHAR(100) NOT NULL,
                         total NUMERIC(12, 2) NOT NULL,
                         estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
                         fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT chk_pedido_total
                             CHECK (total >= 0),

                         CONSTRAINT chk_pedido_estado
                             CHECK (estado IN ('PENDIENTE', 'PAGADO', 'ENVIADO'))
);

-- ==========================================
-- 5. DETALLES DE PEDIDO
-- ==========================================

CREATE TABLE detalle_pedidos (
                                 id UUID PRIMARY KEY,
                                 pedido_id UUID NOT NULL,
                                 producto_id UUID NOT NULL,
                                 cantidad INTEGER NOT NULL,
                                 precio_unitario NUMERIC(12, 2) NOT NULL,

                                 CONSTRAINT chk_detalle_cantidad
                                     CHECK (cantidad > 0),

                                 CONSTRAINT chk_detalle_precio
                                     CHECK (precio_unitario >= 0),

                                 CONSTRAINT fk_detalle_pedido
                                     FOREIGN KEY (pedido_id)
                                         REFERENCES pedidos(id)
                                         ON DELETE CASCADE,

                                 CONSTRAINT fk_detalle_producto
                                     FOREIGN KEY (producto_id)
                                         REFERENCES productos(id)
);

-- ==========================================
-- INDICES
-- ==========================================

CREATE INDEX idx_producto_categoria
    ON productos(categoria_id);

CREATE INDEX idx_producto_marca
    ON productos(marca_id);

CREATE INDEX idx_pedido_fecha
    ON pedidos(fecha_creacion);

CREATE INDEX idx_detalle_pedido
    ON detalle_pedidos(pedido_id);
