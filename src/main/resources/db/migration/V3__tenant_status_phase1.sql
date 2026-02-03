ALTER TYPE tenant_status RENAME TO tenant_status_old;

CREATE TYPE tenant_status AS ENUM ('APPROVED', 'SUSPENDED');

ALTER TABLE tenant
  ALTER COLUMN status TYPE tenant_status
  USING (
    CASE
      WHEN status::text IN ('ACTIVE', 'PENDING') THEN 'APPROVED'
      ELSE status::text
    END
  )::tenant_status;

DROP TYPE tenant_status_old;
