-- Chỉ chạy trên DB cũ sau khi các ứng dụng đã bỏ ánh xạ cột này.
DO $migration$
BEGIN
    SET LOCAL lock_timeout = '5s';
    LOCK TABLE public.payments IN ACCESS EXCLUSIVE MODE;

    IF EXISTS (
        SELECT FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'payments'
          AND column_name = 'transaction_code'
    ) THEN
        IF EXISTS (SELECT FROM public.payments WHERE transaction_code IS NOT NULL) THEN
            RAISE EXCEPTION 'Cột payments.transaction_code còn dữ liệu. Dừng để đối chiếu.';
        END IF;

        ALTER TABLE public.payments DROP COLUMN transaction_code RESTRICT;
    END IF;
END;
$migration$;
