-- Stop application writes before running. Any failed check rolls back the whole block.
DO $migration$
DECLARE
    bad_log text;
    mismatch record;
    fk record;
    has_fk boolean := false;
BEGIN
    LOCK TABLE public.orders, public.order_items, public.inventory_logs IN SHARE ROW EXCLUSIVE MODE;
    ALTER TABLE public.inventory_logs ADD COLUMN IF NOT EXISTS order_id VARCHAR(255);

    -- Only unlinked system logs use the legacy formats. Never rewrite note.
    -- A raw order ID might itself look like ORDER:<id>. Reject multiple matches.
    WITH candidates AS (
        SELECT l.log_id, min(o.order_id) AS order_id
        FROM public.inventory_logs l
        JOIN public.orders o ON
            (l.action_type = 'EXPORT' AND (o.order_id = l.note
                OR (starts_with(l.note, 'ORDER:') AND o.order_id = substr(l.note, 7))))
            OR (l.action_type = 'IMPORT' AND starts_with(l.note, 'CANCEL_ORDER:')
                AND o.order_id = substr(l.note, 14))
        WHERE l.admin_id IS NULL AND l.order_id IS NULL
        GROUP BY l.log_id
        HAVING count(*) = 1
    )
    UPDATE public.inventory_logs l SET order_id = c.order_id
    FROM candidates c
    WHERE l.log_id = c.log_id AND EXISTS (
        SELECT FROM public.order_items i
        WHERE i.order_id = c.order_id AND i.variant_id = l.variant_id
    );

    SELECT l.log_id INTO bad_log
    FROM public.inventory_logs l
    WHERE (l.admin_id IS NOT NULL AND l.order_id IS NOT NULL)
       OR (l.admin_id IS NULL AND (
           l.order_id IS NULL
           OR ((l.action_type = 'EXPORT' AND l.quantity_change < 0)
            OR (l.action_type = 'IMPORT' AND l.quantity_change > 0)) IS NOT TRUE
           OR NOT EXISTS (SELECT FROM public.order_items i
                          WHERE i.order_id = l.order_id AND i.variant_id = l.variant_id)
       ))
    ORDER BY l.log_id LIMIT 1;
    IF FOUND THEN
        RAISE EXCEPTION 'Phiếu % mơ hồ, sai loại, sai nguồn hoặc không khớp dòng đơn. Cần đối chiếu.', bad_log;
    END IF;

    -- Check quantities independently of the notes, including missing exports on pending orders.
    WITH items AS (
        SELECT order_id, variant_id, sum(quantity) AS qty
        FROM public.order_items GROUP BY order_id, variant_id
    ), movements AS (
        SELECT order_id, variant_id,
               -sum(quantity_change) FILTER (WHERE action_type = 'EXPORT') AS sold,
               sum(quantity_change) FILTER (WHERE action_type = 'IMPORT') AS restored
        FROM public.inventory_logs WHERE admin_id IS NULL
        GROUP BY order_id, variant_id
    )
    SELECT i.order_id, i.variant_id, i.qty, coalesce(m.sold, 0) AS sold,
           coalesce(m.restored, 0) AS restored INTO mismatch
    FROM items i JOIN public.orders o USING (order_id)
    LEFT JOIN movements m USING (order_id, variant_id)
    WHERE coalesce(m.sold, 0) <> CASE WHEN o.status = 'DRAFT' THEN 0 ELSE i.qty END
       OR coalesce(m.restored, 0) <> CASE WHEN o.status = 'CANCELLED' THEN i.qty ELSE 0 END
    ORDER BY i.order_id, i.variant_id LIMIT 1;
    IF FOUND THEN
        RAISE EXCEPTION 'Đơn %, biến thể % không khớp: đặt %, xuất %, hoàn %',
            mismatch.order_id, mismatch.variant_id, mismatch.qty, mismatch.sold, mismatch.restored;
    END IF;

    FOR fk IN
        SELECT c.conname, c.convalidated, c.confdeltype, c.confupdtype
        FROM pg_constraint c
        JOIN pg_attribute a ON a.attrelid = c.conrelid AND c.conkey = ARRAY[a.attnum]
        JOIN pg_attribute b ON b.attrelid = c.confrelid AND c.confkey = ARRAY[b.attnum]
        WHERE c.contype = 'f' AND c.conrelid = 'public.inventory_logs'::regclass
          AND c.confrelid = 'public.orders'::regclass
          AND a.attname = 'order_id' AND b.attname = 'order_id'
    LOOP
        has_fk := true;
        IF fk.confdeltype NOT IN ('a','r') OR fk.confupdtype NOT IN ('a','r') THEN
            RAISE EXCEPTION 'Kiểm tra quy tắc xóa và cập nhật của FK %', fk.conname;
        END IF;
        IF NOT fk.convalidated THEN
            EXECUTE format('ALTER TABLE public.inventory_logs VALIDATE CONSTRAINT %I', fk.conname);
        END IF;
    END LOOP;
    IF NOT has_fk THEN
        ALTER TABLE public.inventory_logs ADD CONSTRAINT fk_inventory_logs_order
            FOREIGN KEY (order_id) REFERENCES public.orders(order_id);
    END IF;
    CREATE INDEX IF NOT EXISTS idx_inventory_logs_order_variant
        ON public.inventory_logs (order_id, variant_id) WHERE order_id IS NOT NULL;
END;
$migration$;

SELECT conname, pg_get_constraintdef(oid), convalidated FROM pg_constraint
WHERE contype = 'f' AND conrelid = 'public.inventory_logs'::regclass
  AND confrelid = 'public.orders'::regclass;
