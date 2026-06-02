CREATE TABLE IF NOT EXISTS warehouse_scans (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    order_id UUID REFERENCES orders(id),
    package_code VARCHAR(120) NOT NULL,
    action VARCHAR(64) NOT NULL,
    bin_code VARCHAR(80),
    note TEXT,
    scanned_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS inventory_items (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    sku VARCHAR(120) NOT NULL,
    name VARCHAR(220) NOT NULL,
    warehouse_code VARCHAR(80) NOT NULL,
    quantity_on_hand INTEGER NOT NULL,
    reorder_threshold INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (organization_id, sku, warehouse_code)
);

CREATE TABLE IF NOT EXISTS inventory_adjustments (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    inventory_item_id UUID NOT NULL REFERENCES inventory_items(id),
    quantity_delta INTEGER NOT NULL,
    reason VARCHAR(160) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS vehicles (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    registration_number VARCHAR(80) NOT NULL,
    vehicle_type VARCHAR(80) NOT NULL,
    assigned_driver_name VARCHAR(180),
    availability_status VARCHAR(64) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (organization_id, registration_number)
);

CREATE TABLE IF NOT EXISTS invoices (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    order_id UUID REFERENCES orders(id),
    customer_name VARCHAR(180) NOT NULL,
    delivery_charge NUMERIC(12, 2) NOT NULL DEFAULT 0,
    cod_amount NUMERIC(12, 2) NOT NULL DEFAULT 0,
    currency CHAR(3) NOT NULL,
    status VARCHAR(64) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS notification_templates (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    template_key VARCHAR(160) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    subject VARCHAR(240) NOT NULL,
    body TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (organization_id, template_key, channel)
);

CREATE TABLE IF NOT EXISTS webhook_subscriptions (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    event_type VARCHAR(120) NOT NULL,
    target_url TEXT NOT NULL,
    signing_secret VARCHAR(255),
    signing_enabled BOOLEAN NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS webhook_delivery_logs (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    webhook_subscription_id UUID NOT NULL REFERENCES webhook_subscriptions(id),
    event_type VARCHAR(120) NOT NULL,
    response_status INTEGER,
    status VARCHAR(64) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO branches (id, organization_id, name, code, address)
VALUES ('00000000-0000-0000-0000-000000000101', '00000000-0000-0000-0000-000000000001', 'Main Branch', 'BR-01', 'Local dispatch branch')
ON CONFLICT (organization_id, code) DO NOTHING;

INSERT INTO warehouses (id, organization_id, branch_id, name, code, address)
VALUES ('00000000-0000-0000-0000-000000000201', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000101', 'Main Warehouse', 'WH-01', 'Local dispatch warehouse')
ON CONFLICT (organization_id, code) DO NOTHING;
