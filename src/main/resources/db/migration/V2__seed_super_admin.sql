-- Default Super Admin
-- Password is: Admin@1234
-- BCrypt hash generated with strength 10
INSERT INTO users (
    id,
    email,
    password,
    full_name,
    phone,
    role,
    is_active,
    created_at,
    updated_at
) VALUES (
             gen_random_uuid(),
             'admin@emergencysync.com',
             '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',
             'Super Admin',
             '03001234567',
             'SUPER_ADMIN',
             true,
             NOW(),
             NOW()
         );
