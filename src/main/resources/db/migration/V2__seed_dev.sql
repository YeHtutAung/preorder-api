INSERT INTO tenant (id, slug, name, status, created_at)
VALUES ('11111111-1111-1111-1111-111111111111', 'demo-shop', 'Demo Shop', 'APPROVED', NOW());

INSERT INTO product (id, tenant_id, slug, title, description, price_amount, currency, active, created_at)
VALUES (
  '22222222-2222-2222-2222-222222222222',
  '11111111-1111-1111-1111-111111111111',
  'vibe-coding',
  'Vibe Coding',
  'Preorder access to the Vibe Coding product.',
  9900,
  'USD',
  true,
  NOW()
);
