-- Down migration for V2__seed_data.sql
DELETE FROM tasks WHERE project_id = 'b2c3d4e5-f6a7-8901-bcde-f12345678901';
DELETE FROM projects WHERE id = 'b2c3d4e5-f6a7-8901-bcde-f12345678901';
DELETE FROM users WHERE id = 'a1b2c3d4-e5f6-7890-abcd-ef1234567890';
