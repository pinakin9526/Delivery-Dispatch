ALTER TABLE users
    ADD COLUMN IF NOT EXISTS password_hash VARCHAR(255),
    ADD COLUMN IF NOT EXISTS provider_subject VARCHAR(255),
    ADD COLUMN IF NOT EXISTS last_login_at TIMESTAMPTZ;

ALTER TABLE orders
    ADD COLUMN IF NOT EXISTS priority VARCHAR(24) NOT NULL DEFAULT 'NORMAL',
    ADD COLUMN IF NOT EXISTS pickup_latitude DOUBLE PRECISION,
    ADD COLUMN IF NOT EXISTS pickup_longitude DOUBLE PRECISION,
    ADD COLUMN IF NOT EXISTS delivery_latitude DOUBLE PRECISION,
    ADD COLUMN IF NOT EXISTS delivery_longitude DOUBLE PRECISION;

ALTER TABLE checkpoint_tokens
    ADD COLUMN IF NOT EXISTS token VARCHAR(160),
    ADD COLUMN IF NOT EXISTS allowed_actions TEXT,
    ADD COLUMN IF NOT EXISTS replay_policy VARCHAR(32) NOT NULL DEFAULT 'ALLOW_MULTIPLE',
    ADD COLUMN IF NOT EXISTS created_by UUID REFERENCES users(id);

CREATE TABLE IF NOT EXISTS checkpoint_audits (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    order_id UUID REFERENCES orders(id),
    checkpoint_token_id UUID REFERENCES checkpoint_tokens(id),
    action VARCHAR(64) NOT NULL,
    otp VARCHAR(32),
    note TEXT,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    proof JSONB NOT NULL DEFAULT '{}'::jsonb,
    user_agent TEXT,
    remote_address VARCHAR(128),
    accepted BOOLEAN NOT NULL,
    message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS system_settings (
    setting_key VARCHAR(120) PRIMARY KEY,
    setting_value TEXT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO organizations (id, name, slug, timezone, currency, deployment_mode)
VALUES ('00000000-0000-0000-0000-000000000001', 'Demo Local Logistics', 'demo-local-logistics', 'Asia/Calcutta', 'INR', 'local')
ON CONFLICT (id) DO NOTHING;
