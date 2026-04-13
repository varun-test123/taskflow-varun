-- Seed user: test@example.com / password123
-- BCrypt hash for "password123" with cost 12
INSERT INTO users (id, name, email, password, created_at)
VALUES (
    'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
    'Test User',
    'test@example.com',
    '$2a$12$LJ3m4ys3uz2GOwTbmGavR.0rkfOEFiAPBfMBOFKCMZKGnOuObiSOm',
    NOW()
);

-- Seed project
INSERT INTO projects (id, name, description, owner_id, created_at)
VALUES (
    'b2c3d4e5-f6a7-8901-bcde-f12345678901',
    'TaskFlow Demo Project',
    'A sample project to demonstrate TaskFlow features',
    'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
    NOW()
);

-- Seed tasks with different statuses
INSERT INTO tasks (id, title, description, status, priority, project_id, assignee_id, due_date, created_at, updated_at)
VALUES
(
    'c3d4e5f6-a7b8-9012-cdef-123456789012',
    'Set up project structure',
    'Initialize the repository and configure build tools',
    'done',
    'high',
    'b2c3d4e5-f6a7-8901-bcde-f12345678901',
    'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
    CURRENT_DATE + INTERVAL '7 days',
    NOW(),
    NOW()
),
(
    'd4e5f6a7-b8c9-0123-defa-234567890123',
    'Implement authentication',
    'Add JWT-based login and registration',
    'in_progress',
    'high',
    'b2c3d4e5-f6a7-8901-bcde-f12345678901',
    'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
    CURRENT_DATE + INTERVAL '14 days',
    NOW(),
    NOW()
),
(
    'e5f6a7b8-c9d0-1234-efab-345678901234',
    'Write API documentation',
    'Document all REST endpoints with examples',
    'todo',
    'medium',
    'b2c3d4e5-f6a7-8901-bcde-f12345678901',
    NULL,
    CURRENT_DATE + INTERVAL '21 days',
    NOW(),
    NOW()
);
