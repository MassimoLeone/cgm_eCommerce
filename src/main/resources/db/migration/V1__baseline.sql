CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE products (
                          id UUID PRIMARY KEY,
                          sku TEXT NOT NULL,
                          name TEXT NOT NULL,
                          price DECIMAL(19,4) NOT NULL,
                          currency CHAR(3) NOT NULL DEFAULT 'EUR',
                          stock INT NOT NULL CHECK (stock >= 0),
                          active BOOLEAN NOT NULL DEFAULT TRUE,
                          version INT NOT NULL DEFAULT 0,
                          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                          updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX ux_product_sku_active ON products(sku) WHERE active;

CREATE TABLE customers (
                           id UUID PRIMARY KEY,
                           full_name TEXT NOT NULL,
                           email TEXT NOT NULL,
                           active BOOLEAN NOT NULL DEFAULT TRUE,
                           created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                           updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX ux_customer_email_active ON customers(email) WHERE active;

CREATE TABLE orders (
                        id UUID PRIMARY KEY,
                        customer_id UUID NOT NULL REFERENCES customers(id),
                        total_amount DECIMAL(19,4) NOT NULL,
                        currency CHAR(3) NOT NULL DEFAULT 'EUR',
                        created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE order_items (
                             id UUID PRIMARY KEY,
                             order_id UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
                             product_id UUID NOT NULL REFERENCES products(id),
                             quantity INT NOT NULL CHECK (quantity > 0),
                             unit_price DECIMAL(19,4) NOT NULL,
                             currency CHAR(3) NOT NULL DEFAULT 'EUR'
);
CREATE INDEX ix_order_item_order ON order_items(order_id);
CREATE INDEX ix_order_item_product ON order_items(product_id);
CREATE INDEX ix_order_item_product_order ON order_items(product_id, order_id);

CREATE TABLE idempotency_keys (
                                  key VARCHAR(255) PRIMARY KEY,
                                  request_hash TEXT NOT NULL,
                                  status_code INT NOT NULL,
                                  response JSONB NOT NULL,
                                  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX ix_idem_created ON idempotency_keys(created_at);