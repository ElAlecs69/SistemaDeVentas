-- Trigger para actualizar stock cuando se agrega un item a una venta
CREATE OR REPLACE TRIGGER trg_actualizar_stock_venta
AFTER INSERT ON sale_items
FOR EACH ROW
BEGIN
    -- Restar del stock del producto
    UPDATE products 
    SET stock = stock - :NEW.quantity,
        last_updated = SYSDATE
    WHERE product_id = :NEW.product_id;
    
    -- Mensaje para verificar que se ejecutó
    DBMS_OUTPUT.PUT_LINE('⚡ Trigger ejecutado: Producto ' || :NEW.product_id || 
                        ' stock reducido en ' || :NEW.quantity);
END;
/

-- Habilitar la salida de mensajes para ver el log
SET SERVEROUTPUT ON;

-- Probar el trigger
INSERT INTO sale_items(sale_item_id, sale_id, product_id, quantity, unit_price)
VALUES (seq_sale_item_id.NEXTVAL, 1, 1, 2, 100.00);

-- Verificar el stock antes y después
SELECT product_id, name, stock, last_updated 
FROM products 
WHERE product_id = 1;

-- Si necesitas revertir el trigger:
-- DROP TRIGGER trg_actualizar_stock_venta;
