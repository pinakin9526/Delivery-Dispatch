ALTER TABLE organizations
    ALTER COLUMN currency TYPE VARCHAR(3);

ALTER TABLE invoices
    ALTER COLUMN currency TYPE VARCHAR(3);
