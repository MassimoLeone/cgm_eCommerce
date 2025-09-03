-- If an old "product" table (singular) exists, rename it
DO $$
BEGIN
  IF to_regclass('public.products') IS NULL AND to_regclass('public.product') IS NOT NULL THEN
ALTER TABLE public.product RENAME TO products;
END IF;
END$$;

-- If "products" still doesn't exist, create it to match the JPA entity
DO $$
BEGIN
  IF to_regclass('public.products') IS NULL THEN
CREATE TABLE public.products (
                                 id UUID PRIMARY KEY,
                                 sku VARCHAR(50) UNIQUE NOT NULL,
                                 name VARCHAR(255) NOT NULL,
                                 price DECIMAL(19,4) NOT NULL,
                                 currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
                                 stock INT NOT NULL,
                                 active BOOLEAN NOT NULL DEFAULT TRUE,
                                 version INT NOT NULL DEFAULT 0,
                                 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                 updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
END IF;
END$$;