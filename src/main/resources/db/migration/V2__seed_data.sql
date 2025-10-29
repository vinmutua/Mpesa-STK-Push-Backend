-- Insert default admin user
-- Password: admin123 (bcrypt encrypted)
INSERT INTO users (name, email, password, phone, enabled) VALUES
('Admin User', 'admin@example.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', '+254712345678', true),
('Test User', 'user@example.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', '+254787654321', true);

-- Assign roles
INSERT INTO user_roles (user_id, role) VALUES
(1, 'ADMIN'),
(1, 'USER'),
(2, 'USER');

-- Insert sample orders
INSERT INTO orders (order_number, user_id, amount, currency, items, status) VALUES
('ORD-001', 2, 1000.00, 'KES', '{"items": [{"name": "Product A", "qty": 1}]}', 'PENDING'),
('ORD-002', 2, 2500.00, 'KES', '{"items": [{"name": "Product B", "qty": 2}]}', 'PENDING');
