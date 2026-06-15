
CREATE DATABASE IF NOT EXISTS sports_equipment_db;
USE sports_equipment_db;

CREATE TABLE IF NOT EXISTS admin (
    admin_id    INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    is_locked   TINYINT(1)   DEFAULT 0,
    failed_attempts INT      DEFAULT 0
);


CREATE TABLE IF NOT EXISTS users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    phone       CHAR(10)     NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    department  VARCHAR(100) NOT NULL,
    password    VARCHAR(255) NOT NULL,
    is_locked   TINYINT(1)   DEFAULT 0,
    failed_attempts INT      DEFAULT 0
);

CREATE TABLE IF NOT EXISTS equipment (
    equipment_id       VARCHAR(20)  PRIMARY KEY,
    equipment_name     VARCHAR(100) NOT NULL,
    category           VARCHAR(100) NOT NULL,
    brand              VARCHAR(100) NOT NULL,
    quantity           INT          NOT NULL CHECK (quantity > 0),
    available_quantity INT          NOT NULL,
    purchase_date      DATE         NOT NULL,
    condition_status   VARCHAR(50)  NOT NULL,
    shelf_number       VARCHAR(20)  NOT NULL
);

CREATE TABLE IF NOT EXISTS issue_records (
    issue_id             INT AUTO_INCREMENT PRIMARY KEY,
    user_id              INT          NOT NULL,
    equipment_id         VARCHAR(20)  NOT NULL,
    issue_date           DATE         NOT NULL,
    expected_return_date DATE         NOT NULL,
    actual_return_date   DATE         DEFAULT NULL,
    fine                 DECIMAL(10,2) DEFAULT 0.00,
    status               ENUM('ISSUED','RETURNED','OVERDUE','LOST') DEFAULT 'ISSUED',
    FOREIGN KEY (user_id)      REFERENCES users(user_id)      ON DELETE CASCADE,
    FOREIGN KEY (equipment_id) REFERENCES equipment(equipment_id) ON DELETE CASCADE
);

INSERT INTO admin (username, password) VALUES
('admin', 'admin123'),
('superadmin', 'super@123');

INSERT INTO users (name, phone, email, department, password) VALUES
('Arjun Sharma',   '9876543210', 'arjun@college.edu',   'Computer Science', 'pass1234'),
('Priya Nair',     '8765432109', 'priya@college.edu',   'Mechanical',        'pass1234'),
('Ravi Kumar',     '7654321098', 'ravi@college.edu',    'Civil',             'pass1234'),
('Sneha Reddy',    '6543210987', 'sneha@college.edu',   'Electronics',       'pass1234'),
('Mohan Verma',    '9123456780', 'mohan@college.edu',   'Physics',           'pass1234');

INSERT INTO equipment (equipment_id, equipment_name, category, brand, quantity, available_quantity, purchase_date, condition_status, shelf_number) VALUES
('EQ001', 'Cricket Bat',        'Cricket',    'SS',       10, 8,  '2023-01-15', 'Good',      'A1'),
('EQ002', 'Football',           'Football',   'Nivia',    15, 12, '2023-02-20', 'Good',      'A2'),
('EQ003', 'Badminton Racket',   'Badminton',  'Yonex',    20, 18, '2023-03-10', 'Excellent', 'B1'),
('EQ004', 'Tennis Racket',      'Tennis',     'Wilson',    8,  6, '2023-04-05', 'Good',      'B2'),
('EQ005', 'Basketball',         'Basketball', 'Spalding', 12, 10, '2023-05-12', 'Good',      'C1'),
('EQ006', 'Volleyball',         'Volleyball', 'Cosco',    10,  9, '2023-06-18', 'Fair',      'C2'),
('EQ007', 'Table Tennis Bat',   'Table Tennis','Stag',    25, 22, '2023-07-22', 'Excellent', 'D1'),
('EQ008', 'Hockey Stick',       'Hockey',     'Grays',     6,  4, '2022-08-30', 'Fair',      'D2'),
('EQ009', 'Carrom Board',       'Indoor',     'Synco',     5,  5, '2023-09-14', 'Good',      'E1'),
('EQ010', 'Chess Set',          'Indoor',     'Staunton',  8,  8, '2023-10-01', 'Excellent', 'E2');

INSERT INTO issue_records (user_id, equipment_id, issue_date, expected_return_date, actual_return_date, fine, status) VALUES
(1, 'EQ001', '2024-01-10', '2024-01-17', '2024-01-16', 0.00,  'RETURNED'),
(2, 'EQ003', '2024-01-15', '2024-01-22', NULL,          0.00,  'ISSUED'),
(3, 'EQ002', '2024-01-05', '2024-01-12', '2024-01-20', 400.00,'RETURNED'),
(4, 'EQ004', '2024-01-18', '2024-01-25', NULL,          0.00,  'ISSUED'),
(5, 'EQ006', '2024-01-20', '2024-01-27', NULL,          0.00,  'ISSUED');

SELECT 'Database setup complete!' AS Status;
SELECT COUNT(*) AS admin_count    FROM admin;
SELECT COUNT(*) AS user_count     FROM users;
SELECT COUNT(*) AS equipment_count FROM equipment;
SELECT COUNT(*) AS issue_count    FROM issue_records;
