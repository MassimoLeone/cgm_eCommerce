
CREATE TABLE IF NOT EXISTS public.products (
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

CREATE TABLE IF NOT EXISTS public.customers (
                                                id UUID PRIMARY KEY,
                                                full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
    );

CREATE TABLE IF NOT EXISTS public.orders (
                                             id UUID PRIMARY KEY,
                                             customer_id UUID NOT NULL REFERENCES customers(id),
    total_amount DECIMAL(19,4) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
    );

CREATE TABLE IF NOT EXISTS public.order_items (
                                                  id UUID PRIMARY KEY,
                                                  order_id UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id),
    quantity INT NOT NULL,
    unit_price DECIMAL(19,4) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'EUR'
    );

CREATE TABLE IF NOT EXISTS public.idempotency_keys (
                                                       key VARCHAR(255) PRIMARY KEY,
    request_hash TEXT NOT NULL,
    status_code INT NOT NULL,
    response JSONB NOT NULL,
    tenant_id UUID NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
    );
