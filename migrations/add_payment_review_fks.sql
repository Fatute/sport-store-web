-- PostgreSQL: show any rows blocking the one-payment-per-order rule.
SELECT order_id, count(*) AS payment_count
FROM public.payments
GROUP BY order_id
HAVING order_id IS NULL OR count(*) > 1;

DO $$
DECLARE
    link record;
BEGIN
    ALTER TABLE public.payments ALTER COLUMN order_id SET NOT NULL;
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint c
        JOIN pg_attribute a ON a.attrelid = c.conrelid AND c.conkey = ARRAY[a.attnum]
        WHERE c.conrelid = 'public.payments'::regclass
          AND c.contype IN ('u', 'p') AND a.attname = 'order_id'
    ) THEN
        ALTER TABLE public.payments ADD CONSTRAINT uq_payments_order UNIQUE (order_id);
    END IF;

    FOR link IN SELECT * FROM (VALUES
        ('payments', 'order_id',   'orders',   'fk_payments_order'),
        ('reviews',  'user_id',    'users',    'fk_reviews_user'),
        ('reviews',  'product_id', 'products', 'fk_reviews_product')
    ) AS links(child_table, key_column, parent_table, fk_name)
    LOOP
        IF NOT EXISTS (
            SELECT 1 FROM pg_constraint c
            JOIN pg_attribute a ON a.attrelid = c.conrelid AND c.conkey = ARRAY[a.attnum]
            JOIN pg_attribute b ON b.attrelid = c.confrelid AND c.confkey = ARRAY[b.attnum]
            WHERE c.contype = 'f'
              AND c.conrelid = format('public.%I', link.child_table)::regclass
              AND c.confrelid = format('public.%I', link.parent_table)::regclass
              AND a.attname = link.key_column AND b.attname = link.key_column
        ) THEN
            EXECUTE format(
                'ALTER TABLE public.%I ADD CONSTRAINT %I FOREIGN KEY (%I) REFERENCES public.%I (%I)',
                link.child_table, link.fk_name, link.key_column, link.parent_table, link.key_column
            );
        END IF;
    END LOOP;
END;
$$;

SELECT conrelid::regclass AS child_table, conname, pg_get_constraintdef(oid), convalidated
FROM pg_constraint
WHERE contype IN ('f', 'u') AND conrelid IN ('public.payments'::regclass, 'public.reviews'::regclass);
