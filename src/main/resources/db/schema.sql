-- Laundry Link shared schema. Run through DatabaseInitializer after the database exists.
CREATE TABLE IF NOT EXISTS customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    phone VARCHAR(30) NOT NULL UNIQUE,
    email VARCHAR(180) NOT NULL UNIQUE,
    cnic VARCHAR(30),
    password_hash CHAR(64) NOT NULL,
    password_salt CHAR(32) NOT NULL,
    account_status VARCHAR(40) NOT NULL,
    registration_date DATE NOT NULL,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    is_locked BOOLEAN NOT NULL DEFAULT FALSE,
    locked_by_user VARCHAR(120),
    CONSTRAINT chk_customers_status CHECK (account_status IN ('Pending verification', 'Active', 'Inactive'))
);

CREATE TABLE IF NOT EXISTS staff (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    password_salt CHAR(32) NOT NULL,
    role VARCHAR(80) NOT NULL,
    employment_status VARCHAR(40) NOT NULL DEFAULT 'Active'
);

CREATE TABLE IF NOT EXISTS admins (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    phone VARCHAR(30) NOT NULL,
    password_hash CHAR(64) NOT NULL,
    password_salt CHAR(32) NOT NULL,
    role VARCHAR(80) NOT NULL DEFAULT 'Owner'
);

CREATE TABLE IF NOT EXISTS laundry_services (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    price_per_item DECIMAL(10,2) NOT NULL CHECK (price_per_item >= 0),
    availability_status VARCHAR(40) NOT NULL DEFAULT 'Available'
);

CREATE TABLE IF NOT EXISTS equipment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    type VARCHAR(80) NOT NULL,
    availability_status VARCHAR(40) NOT NULL DEFAULT 'Available',
    maintenance_status VARCHAR(40) NOT NULL DEFAULT 'Ready'
);

CREATE TABLE IF NOT EXISTS suppliers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(180),
    address VARCHAR(250)
);

CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date DATETIME NOT NULL,
    order_status VARCHAR(30) NOT NULL,
    payment_status VARCHAR(30) NOT NULL DEFAULT 'Unpaid',
    total_amount DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (total_amount >= 0),
    received_date DATETIME,
    completed_date DATETIME,
    last_updated DATETIME NOT NULL,
    target_completion_time DATETIME,
    cancellation_date DATETIME,
    is_locked BOOLEAN NOT NULL DEFAULT FALSE,
    locked_by_staff_id INT,
    priority INT NOT NULL DEFAULT 0,
    KEY idx_orders_status_date (order_status, order_date),
    KEY idx_orders_customer_date (customer_id, order_date),
    CONSTRAINT chk_orders_status CHECK (order_status IN ('Pending', 'Received', 'Processing', 'Ready', 'Completed', 'Cancelled')),
    CONSTRAINT chk_orders_payment_status CHECK (payment_status IN ('Unpaid', 'PendingCash', 'Paid', 'RefundPending', 'Refunded')),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT fk_orders_locked_staff FOREIGN KEY (locked_by_staff_id) REFERENCES staff(id)
);

CREATE TABLE IF NOT EXISTS order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    item_type VARCHAR(100) NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    special_instructions VARCHAR(500),
    unit_price DECIMAL(10,2) NOT NULL CHECK (unit_price >= 0),
    subtotal DECIMAL(10,2) NOT NULL CHECK (subtotal >= 0),
    preferred_service_id INT,
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_order_items_service FOREIGN KEY (preferred_service_id) REFERENCES laundry_services(id)
);

CREATE TABLE IF NOT EXISTS order_staff (
    order_id INT NOT NULL,
    staff_id INT NOT NULL,
    PRIMARY KEY (order_id, staff_id),
    CONSTRAINT fk_order_staff_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_order_staff_staff FOREIGN KEY (staff_id) REFERENCES staff(id)
);

CREATE TABLE IF NOT EXISTS service_assignments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    assigned_date DATE NOT NULL,
    assignment_status VARCHAR(40) NOT NULL,
    start_time DATETIME,
    end_time DATETIME,
    order_item_id INT NOT NULL,
    service_id INT NOT NULL,
    staff_id INT NOT NULL,
    equipment_id INT,
    queue_priority INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_assignments_item FOREIGN KEY (order_item_id) REFERENCES order_items(id),
    CONSTRAINT fk_assignments_service FOREIGN KEY (service_id) REFERENCES laundry_services(id),
    CONSTRAINT fk_assignments_staff FOREIGN KEY (staff_id) REFERENCES staff(id),
    CONSTRAINT fk_assignments_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id)
);

CREATE TABLE IF NOT EXISTS payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL UNIQUE,
    customer_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL CHECK (amount >= 0),
    payment_method VARCHAR(30) NOT NULL,
    payment_status VARCHAR(30) NOT NULL,
    transaction_id VARCHAR(120) UNIQUE,
    payment_date DATETIME,
    CONSTRAINT chk_payments_method CHECK (payment_method IN ('CASH', 'CARD', 'BANK_TRANSFER', 'EASYPAISA')),
    CONSTRAINT chk_payments_status CHECK (payment_status IN ('Unpaid', 'PendingCash', 'Paid', 'RefundPending', 'Refunded')),
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_payments_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE IF NOT EXISTS refunds (
    id INT AUTO_INCREMENT PRIMARY KEY,
    payment_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL CHECK (amount >= 0),
    refund_status VARCHAR(30) NOT NULL,
    refund_date DATETIME,
    reason VARCHAR(300),
    payment_method VARCHAR(30),
    CONSTRAINT fk_refunds_payment FOREIGN KEY (payment_id) REFERENCES payments(id)
);

CREATE TABLE IF NOT EXISTS feedback (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_id INT NOT NULL UNIQUE,
    reaction VARCHAR(20) NOT NULL,
    comments VARCHAR(500),
    submission_date DATETIME NOT NULL,
    CONSTRAINT chk_feedback_reaction CHECK (reaction IN ('HAPPY', 'SAD', 'NEUTRAL', 'EXCITED')),
    CONSTRAINT fk_feedback_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT fk_feedback_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE TABLE IF NOT EXISTS inventory_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(120) NOT NULL UNIQUE,
    quantity_in_stock INT NOT NULL CHECK (quantity_in_stock >= 0),
    unit VARCHAR(40) NOT NULL,
    unit_cost DECIMAL(10,2) NOT NULL CHECK (unit_cost >= 0),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    order_threshold INT NOT NULL CHECK (order_threshold >= 0),
    KEY idx_inventory_low_stock (is_active, quantity_in_stock, order_threshold)
);

CREATE TABLE IF NOT EXISTS inventory_transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    inventory_item_id INT NOT NULL,
    supplier_id INT,
    authorized_by_admin_id INT,
    transaction_type VARCHAR(60) NOT NULL,
    quantity_changed INT NOT NULL CHECK (quantity_changed <> 0),
    unit_cost DECIMAL(10,2) NOT NULL CHECK (unit_cost >= 0),
    transaction_date DATETIME NOT NULL,
    notes VARCHAR(500),
    CONSTRAINT fk_inventory_transactions_item FOREIGN KEY (inventory_item_id) REFERENCES inventory_items(id),
    CONSTRAINT fk_inventory_transactions_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    CONSTRAINT fk_inventory_transactions_admin FOREIGN KEY (authorized_by_admin_id) REFERENCES admins(id)
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id INT NOT NULL,
    timestamp DATETIME NOT NULL,
    details VARCHAR(1000),
    performed_by_user_id INT,
    performed_by_role VARCHAR(20),
    admin_id INT,
    staff_id INT,
    customer_id INT,
    CONSTRAINT fk_audit_admin FOREIGN KEY (admin_id) REFERENCES admins(id),
    CONSTRAINT fk_audit_staff FOREIGN KEY (staff_id) REFERENCES staff(id),
    CONSTRAINT fk_audit_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT chk_audit_actor CHECK (
        (admin_id IS NOT NULL) + (staff_id IS NOT NULL) + (customer_id IS NOT NULL) <= 1
    )
);

CREATE TABLE IF NOT EXISTS performance_reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    admin_id INT NOT NULL,
    report_type VARCHAR(100) NOT NULL,
    start_date DATETIME NOT NULL,
    end_date DATETIME NOT NULL,
    file_format VARCHAR(20) NOT NULL,
    generated_at DATETIME,
    file_location VARCHAR(500),
    CONSTRAINT fk_performance_reports_admin FOREIGN KEY (admin_id) REFERENCES admins(id)
);

