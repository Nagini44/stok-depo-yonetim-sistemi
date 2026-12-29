-- Trigger ve Stored Procedure tanımları

-- Stok hareketi sonrası stok miktarını günceller
CREATE OR REPLACE FUNCTION fn_update_stock_on_movement()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_current_qty INT;
BEGIN
    IF NEW.movement_type = 'IN' THEN
        RAISE NOTICE '[TRIGGER] trg_update_stock_on_movement (AFTER INSERT ON stock_movements) çalıştı -> Ürün ID: %, Depo ID: %, Stok +% artırılıyor.',
            NEW.product_id, NEW.warehouse_id, NEW.quantity;

        INSERT INTO stocks (product_id, warehouse_id, quantity, minimum_stock, updated_at)
        VALUES (NEW.product_id, NEW.warehouse_id, NEW.quantity, 10, CURRENT_TIMESTAMP)
        ON CONFLICT (product_id, warehouse_id)
        DO UPDATE SET
            quantity   = stocks.quantity + EXCLUDED.quantity,
            updated_at = CURRENT_TIMESTAMP;

    ELSIF NEW.movement_type = 'OUT' THEN
        SELECT quantity INTO v_current_qty
        FROM stocks
        WHERE product_id = NEW.product_id AND warehouse_id = NEW.warehouse_id
        FOR UPDATE;

        IF v_current_qty IS NULL OR v_current_qty < NEW.quantity THEN
            RAISE EXCEPTION 'Yetersiz stok! Mevcut miktar: %, talep edilen çıkış: %',
                COALESCE(v_current_qty, 0), NEW.quantity;
        END IF;

        RAISE NOTICE '[TRIGGER] trg_update_stock_on_movement (AFTER INSERT ON stock_movements) çalıştı -> Ürün ID: %, Depo ID: %, Stok -% düşürülüyor (Önceki: %, Yeni: %).',
            NEW.product_id, NEW.warehouse_id, NEW.quantity, v_current_qty, (v_current_qty - NEW.quantity);

        UPDATE stocks
        SET quantity   = quantity - NEW.quantity,
            updated_at = CURRENT_TIMESTAMP
        WHERE product_id = NEW.product_id AND warehouse_id = NEW.warehouse_id;
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_update_stock_on_movement ON stock_movements;
CREATE TRIGGER trg_update_stock_on_movement
AFTER INSERT ON stock_movements
FOR EACH ROW
EXECUTE FUNCTION fn_update_stock_on_movement();


-- Stok miktarı minimum seviyenin altına düştüğünde uyarı oluşturur/çözer
CREATE OR REPLACE FUNCTION fn_check_min_stock()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_product_name   VARCHAR(150);
    v_warehouse_name VARCHAR(120);
    v_open_alert_id  INT;
BEGIN
    SELECT product_name INTO v_product_name FROM products WHERE product_id = NEW.product_id;
    SELECT warehouse_name INTO v_warehouse_name FROM warehouses WHERE warehouse_id = NEW.warehouse_id;

    SELECT alert_id INTO v_open_alert_id
    FROM stock_alerts
    WHERE stock_id = NEW.stock_id AND is_resolved = FALSE
    LIMIT 1;

    IF NEW.quantity < NEW.minimum_stock THEN
        IF v_open_alert_id IS NULL THEN
            INSERT INTO stock_alerts (
                stock_id, product_id, warehouse_id,
                current_quantity, minimum_stock, alert_message, is_resolved
            ) VALUES (
                NEW.stock_id, NEW.product_id, NEW.warehouse_id,
                NEW.quantity, NEW.minimum_stock,
                FORMAT('%s ürünü %s deposunda kritik seviyenin (%s) altına düştü. Mevcut: %s',
                       v_product_name, v_warehouse_name, NEW.minimum_stock, NEW.quantity),
                FALSE
            );
            RAISE NOTICE '[TRIGGER] trg_check_min_stock (AFTER INSERT/UPDATE ON stocks) çalıştı -> % (%): Yeni kritik stok uyarısı OLUŞTURULDU (% < %).',
                v_product_name, v_warehouse_name, NEW.quantity, NEW.minimum_stock;
        ELSE
            UPDATE stock_alerts
            SET current_quantity = NEW.quantity,
                minimum_stock    = NEW.minimum_stock,
                alert_message    = FORMAT('%s ürünü %s deposunda kritik seviyenin (%s) altına düştü. Mevcut: %s',
                                          v_product_name, v_warehouse_name, NEW.minimum_stock, NEW.quantity)
            WHERE alert_id = v_open_alert_id;
            RAISE NOTICE '[TRIGGER] trg_check_min_stock (AFTER INSERT/UPDATE ON stocks) çalıştı -> % (%): Mevcut kritik stok uyarısı GÜNCELLENDİ (% < %).',
                v_product_name, v_warehouse_name, NEW.quantity, NEW.minimum_stock;
        END IF;
    ELSE
        IF v_open_alert_id IS NOT NULL THEN
            UPDATE stock_alerts
            SET is_resolved      = TRUE,
                current_quantity = NEW.quantity,
                resolved_at      = CURRENT_TIMESTAMP
            WHERE alert_id = v_open_alert_id;
            RAISE NOTICE '[TRIGGER] trg_check_min_stock (AFTER INSERT/UPDATE ON stocks) çalıştı -> % (%): Açık kritik stok uyarısı otomatik ÇÖZÜLDÜ (% >= %).',
                v_product_name, v_warehouse_name, NEW.quantity, NEW.minimum_stock;
        ELSE
            RAISE NOTICE '[TRIGGER] trg_check_min_stock (AFTER INSERT/UPDATE ON stocks) çalıştı -> % (%): Stok seviyesi güvenli (% >= %).',
                v_product_name, v_warehouse_name, NEW.quantity, NEW.minimum_stock;
        END IF;
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_check_min_stock ON stocks;
CREATE TRIGGER trg_check_min_stock
AFTER INSERT OR UPDATE OF quantity, minimum_stock ON stocks
FOR EACH ROW
EXECUTE FUNCTION fn_check_min_stock();


-- Stok girişi prosedürü
CREATE OR REPLACE PROCEDURE sp_stock_entry(
    p_product_id   INT,
    p_warehouse_id INT,
    p_user_id      INT,
    p_supplier_id  INT,
    p_quantity     INT,
    p_note         VARCHAR DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
BEGIN
    IF p_quantity IS NULL OR p_quantity <= 0 THEN
        RAISE EXCEPTION 'Giriş miktarı 0''dan büyük olmalıdır.';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM products WHERE product_id = p_product_id) THEN
        RAISE EXCEPTION 'Ürün bulunamadı (ID: %).', p_product_id;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM warehouses WHERE warehouse_id = p_warehouse_id) THEN
        RAISE EXCEPTION 'Depo bulunamadı (ID: %).', p_warehouse_id;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM users WHERE user_id = p_user_id) THEN
        RAISE EXCEPTION 'Kullanıcı bulunamadı (ID: %).', p_user_id;
    END IF;

    IF p_supplier_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM suppliers WHERE supplier_id = p_supplier_id) THEN
        RAISE EXCEPTION 'Tedarikçi bulunamadı (ID: %).', p_supplier_id;
    END IF;

    RAISE NOTICE '[PROCEDURE] sp_stock_entry çalıştı -> Ürün ID: %, Depo ID: %, Miktar: +%, Kullanıcı ID: %',
        p_product_id, p_warehouse_id, p_quantity, p_user_id;

    INSERT INTO stock_movements (
        product_id, warehouse_id, user_id, supplier_id,
        movement_type, quantity, note, movement_date
    ) VALUES (
        p_product_id, p_warehouse_id, p_user_id, p_supplier_id,
        'IN', p_quantity, COALESCE(p_note, 'Stok girişi'), CURRENT_TIMESTAMP
    );
END;
$$;


-- Stok çıkışı prosedürü
CREATE OR REPLACE PROCEDURE sp_stock_exit(
    p_product_id   INT,
    p_warehouse_id INT,
    p_user_id      INT,
    p_quantity     INT,
    p_note         VARCHAR DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_available INT;
BEGIN
    IF p_quantity IS NULL OR p_quantity <= 0 THEN
        RAISE EXCEPTION 'Çıkış miktarı 0''dan büyük olmalıdır.';
    END IF;

    SELECT quantity INTO v_available
    FROM stocks
    WHERE product_id = p_product_id AND warehouse_id = p_warehouse_id;

    IF v_available IS NULL OR v_available < p_quantity THEN
        RAISE EXCEPTION 'Yetersiz stok! Mevcut miktar: %, istenen çıkış: %',
            COALESCE(v_available, 0), p_quantity;
    END IF;

    RAISE NOTICE '[PROCEDURE] sp_stock_exit çalıştı -> Ürün ID: %, Depo ID: %, Miktar: -%, Kullanıcı ID: %',
        p_product_id, p_warehouse_id, p_quantity, p_user_id;

    INSERT INTO stock_movements (
        product_id, warehouse_id, user_id, supplier_id,
        movement_type, quantity, note, movement_date
    ) VALUES (
        p_product_id, p_warehouse_id, p_user_id, NULL,
        'OUT', p_quantity, COALESCE(p_note, 'Stok çıkışı'), CURRENT_TIMESTAMP
    );
END;
$$;
