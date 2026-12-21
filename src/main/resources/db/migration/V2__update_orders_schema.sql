
-- ==========================================
-- V2: ACTUALIZACION DEL MODULO DE PEDIDOS
-- ==========================================

-- 1. ELIMINAR RESTRICCION ANTERIOR DE ESTADOS

ALTER TABLE pedidos
DROP CONSTRAINT chk_pedido_estado;


-- 2. MIGRAR LOS ESTADOS EXISTENTES

UPDATE pedidos
SET estado = CASE
                 WHEN estado = 'PENDIENTE' THEN 'PENDIENTE_PAGO'
                 WHEN estado = 'PAGADO' THEN 'PAGO_CONFIRMADO'
                 WHEN estado = 'ENVIADO' THEN 'ENVIADO'
                 ELSE estado
    END;


-- 3. AGREGAR CAMPOS A PEDIDOS

ALTER TABLE pedidos
    ADD COLUMN departamento VARCHAR(100);

ALTER TABLE pedidos
    ADD COLUMN metodo_pago VARCHAR(30)
        NOT NULL DEFAULT 'TRANSFERENCIA';

ALTER TABLE pedidos
    ADD COLUMN fecha_pago TIMESTAMPTZ;


-- 4. AGREGAR RESTRICCIONES DE PEDIDOS

ALTER TABLE pedidos
    ADD CONSTRAINT chk_pedido_estado
        CHECK (
            estado IN (
                       'PENDIENTE_PAGO',
                       'PAGO_CONFIRMADO',
                       'EN_PREPARACION',
                       'ENVIADO',
                       'ENTREGADO',
                       'CANCELADO'
                )
            );

ALTER TABLE pedidos
    ADD CONSTRAINT chk_pedido_metodo_pago
        CHECK (metodo_pago IN ('TRANSFERENCIA'));


-- 5. AGREGAR DATOS HISTORICOS A LOS DETALLES

ALTER TABLE detalle_pedidos
    ADD COLUMN nombre_producto VARCHAR(150);

ALTER TABLE detalle_pedidos
    ADD COLUMN sku_producto VARCHAR(50);


-- 6. COMPLETAR LOS DATOS DE LOS DETALLES EXISTENTES

UPDATE detalle_pedidos dp
SET
    nombre_producto = p.nombre,
    sku_producto = p.sku
    FROM productos p
WHERE dp.producto_id = p.id;


-- 7. HACER OBLIGATORIOS LOS DATOS HISTORICOS

ALTER TABLE detalle_pedidos
    ALTER COLUMN nombre_producto SET NOT NULL;

ALTER TABLE detalle_pedidos
    ALTER COLUMN sku_producto SET NOT NULL;


-- 8. INDICE PARA CONSULTAR PEDIDOS POR ESTADO

CREATE INDEX idx_pedido_estado
    ON pedidos(estado);
