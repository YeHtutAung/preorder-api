ALTER TYPE tenant_role RENAME TO tenant_role_old;

CREATE TYPE tenant_role AS ENUM ('TENANT_ADMIN');

ALTER TABLE tenant_user
  ALTER COLUMN role TYPE tenant_role
  USING (
    CASE
      WHEN role::text = 'TENANT_ADMIN' THEN 'TENANT_ADMIN'
      ELSE 'TENANT_ADMIN'
    END
  )::tenant_role;

DROP TYPE tenant_role_old;
