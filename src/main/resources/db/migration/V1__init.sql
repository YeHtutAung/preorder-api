CREATE TYPE tenant_status AS ENUM ('ACTIVE', 'SUSPENDED', 'PENDING');
CREATE TYPE tenant_role AS ENUM ('TENANT_ADMIN');
CREATE TYPE order_status AS ENUM ('PENDING_PAYMENT', 'PAID', 'FULFILLED', 'CANCELLED');

CREATE TABLE tenant (
  id UUID PRIMARY KEY,
  slug VARCHAR(120) NOT NULL UNIQUE,
  name VARCHAR(200) NOT NULL,
  status tenant_status NOT NULL,
  created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE tenant_user (
  id UUID PRIMARY KEY,
  tenant_id UUID NOT NULL REFERENCES tenant(id) ON DELETE RESTRICT,
  user_sub VARCHAR(255) NOT NULL,
  role tenant_role NOT NULL,
  UNIQUE (tenant_id, user_sub)
);

CREATE TABLE product (
  id UUID PRIMARY KEY,
  tenant_id UUID NOT NULL REFERENCES tenant(id) ON DELETE RESTRICT,
  slug VARCHAR(120) NOT NULL,
  title VARCHAR(200) NOT NULL,
  description VARCHAR(2000) NOT NULL,
  price_amount BIGINT NOT NULL,
  currency VARCHAR(3) NOT NULL,
  active BOOLEAN NOT NULL,
  created_at TIMESTAMPTZ NOT NULL,
  UNIQUE (tenant_id, slug)
);

CREATE TABLE orders (
  id UUID PRIMARY KEY,
  tenant_id UUID NOT NULL REFERENCES tenant(id) ON DELETE RESTRICT,
  product_id UUID NOT NULL REFERENCES product(id) ON DELETE RESTRICT,
  order_code VARCHAR(20) NOT NULL UNIQUE,
  customer_name VARCHAR(200) NOT NULL,
  customer_email VARCHAR(320),
  customer_phone VARCHAR(40),
  status order_status NOT NULL,
  payment_reference VARCHAR(200),
  admin_note VARCHAR(1000),
  created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_product_tenant_active ON product(tenant_id, active);
CREATE INDEX idx_orders_tenant_created ON orders(tenant_id, created_at);
CREATE INDEX idx_orders_tenant_code ON orders(tenant_id, order_code);
