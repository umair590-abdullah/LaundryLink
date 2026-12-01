package com.laundrylink.bl;

import com.laundrylink.bl.model.*;
import com.laundrylink.bl.util.PasswordHasher;
import com.laundrylink.db.dao.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Adds predictable demo accounts and records once, after an empty database is prepared. */
public final class DemoDataSeeder {
    private DemoDataSeeder() { }
    private static BigDecimal money(String amount) { return new BigDecimal(amount); }

    public static void seed() {
        CustomerDAO customers = new CustomerDAO();
        StaffDAO staffDao = new StaffDAO();
        AdminDAO adminDao = new AdminDAO();
        LaundryServiceDAO serviceDao = new LaundryServiceDAO();
        EquipmentDAO equipmentDao = new EquipmentDAO();
        SupplierDAO supplierDao = new SupplierDAO();
        InventoryItemDAO inventoryDao = new InventoryItemDAO();
        InventoryTransactionDAO transactionDao = new InventoryTransactionDAO();
        OrderDAO orderDao = new OrderDAO();
        OrderItemDAO itemDao = new OrderItemDAO();
        PaymentDAO paymentDao = new PaymentDAO();
        FeedbackDAO feedbackDao = new FeedbackDAO();
        RefundDAO refundDao = new RefundDAO();
        AuditLogDAO auditDao = new AuditLogDAO();

        Customer ali = customers.save(customer("Ali Khan", "03001111001", "ali@laundrylink.com", "CNIC-ALI", "Customer@123", "Active", true));
        Customer sara = customers.save(customer("Sara Ahmed", "03002222002", "sara@laundrylink.com", "CNIC-SARA", "Customer@123", "Active", true));
        customers.save(customer("Pending Customer", "03003333003", "pending@laundrylink.com", "CNIC-PENDING", "Customer@123", "Pending verification", false));
        customers.save(customer("Inactive Customer", "03004444004", "inactive@laundrylink.com", "CNIC-INACTIVE", "Customer@123", "Inactive", false));

        Staff staff1 = staffDao.save(staff("Staff One", "03005555005", "staff1@laundrylink.com", "Staff@123", "Receptionist"));
        staffDao.save(staff("Staff Two", "03006666006", "staff2@laundrylink.com", "Staff@123", "Laundry Staff"));
        Admin admin = adminDao.save(admin("Laundry Owner", "03007777007", "admin@laundrylink.com", "Admin@123"));

        LaundryService wash = serviceDao.save(service("Wash", "Standard wash per item", "150", "Available"));
        LaundryService dryClean = serviceDao.save(service("Dry Clean", "Careful dry cleaning per item", "600", "Available"));
        LaundryService ironing = serviceDao.save(service("Ironing", "Standard ironing per item", "200", "Available"));
        LaundryService steam = serviceDao.save(service("Steam Ironing", "Steam finish per item", "300", "Unavailable"));
        LaundryService delicate = serviceDao.save(service("Delicate Wash", "Gentle wash for delicate fabrics", "450", "Available"));

        equipmentDao.save(new Equipment(0, "Washer 1", "Washing machine", "Available", "Ready"));
        equipmentDao.save(new Equipment(0, "Washer 2", "Washing machine", "Available", "Ready"));
        equipmentDao.save(new Equipment(0, "Washer 3", "Washing machine", "Available", "Ready"));
        equipmentDao.save(new Equipment(0, "Dryer 1", "Dryer", "Available", "Ready"));
        equipmentDao.save(new Equipment(0, "Iron Station 1", "Iron station", "Available", "Ready"));
        equipmentDao.save(new Equipment(0, "Iron Station 2", "Iron station", "Unavailable", "Maintenance"));

        Supplier fresh = supplierDao.save(new Supplier(0, "Fresh Supplies", "021-5550101", "sales@freshsupplies.com", "Karachi"));
        Supplier clean = supplierDao.save(new Supplier(0, "Clean Stock Co.", "021-5550102", "hello@cleanstock.com", "Karachi"));
        InventoryItem detergent = inventoryDao.save(new InventoryItem(0, "Detergent", 50, "bottles", money("450.00"), true, 15));
        InventoryItem bleach = inventoryDao.save(new InventoryItem(0, "Bleach", 5, "bottles", money("300.00"), true, 10));
        InventoryItem hangers = inventoryDao.save(new InventoryItem(0, "Hangers", 100, "pieces", money("25.00"), true, 25));
        InventoryItem covers = inventoryDao.save(new InventoryItem(0, "Plastic covers", 200, "pieces", money("8.00"), true, 50));
        transactionDao.save(stockTransaction(detergent, fresh, admin, 50, "Opening demo balance"));
        transactionDao.save(stockTransaction(bleach, fresh, admin, 5, "Opening demo balance - reorder soon"));
        transactionDao.save(stockTransaction(hangers, clean, admin, 100, "Opening demo balance"));
        transactionDao.save(stockTransaction(covers, clean, admin, 200, "Opening demo balance"));
        auditDao.save(new AuditLog(0, "Seeded demo inventory", "Inventory", detergent.getId(), LocalDateTime.now(), "Demo stock records created.", admin));

        LocalDateTime now = LocalDateTime.now();
        Order pending = createOrder(orderDao, itemDao, ali, now.minusHours(2), OrderStatus.PENDING, PaymentStatus.UNPAID, wash, "Shirt", 3, 0);
        Order received = createOrder(orderDao, itemDao, ali, now.minusHours(1), OrderStatus.RECEIVED, PaymentStatus.PENDING_CASH, ironing, "Trousers", 2, 0);
        Order processing = createOrder(orderDao, itemDao, ali, now.minusDays(1), OrderStatus.PROCESSING, PaymentStatus.PAID, wash, "T-shirt", 4, 1);
        Order ready = createOrder(orderDao, itemDao, sara, now.minusDays(2), OrderStatus.READY, PaymentStatus.PAID, delicate, "Scarf", 2, 2);
        Order completedWithFeedback = createOrder(orderDao, itemDao, sara, now.minusDays(3), OrderStatus.COMPLETED, PaymentStatus.PAID, dryClean, "Coat", 1, 3);
        Order completedNoFeedback = createOrder(orderDao, itemDao, ali, now.minusDays(5), OrderStatus.COMPLETED, PaymentStatus.UNPAID, ironing, "Shirt", 1, 1);
        Order cancelled = createOrder(orderDao, itemDao, sara, now.minusDays(4), OrderStatus.CANCELLED, PaymentStatus.UNPAID, wash, "Dress", 1, 0);
        completedWithFeedback.setFeedback(new Feedback(0, Reaction.HAPPY, "Great service!", now.minusDays(2), sara, completedWithFeedback));
        feedbackDao.save(completedWithFeedback.getFeedback());
        // Keep service variables referenced in the starter dataset for clear beginner examples.
        List.of(steam, pending, received, processing, ready, completedNoFeedback, cancelled, staff1, detergent);
    }

    private static Customer customer(String name, String phone, String email, String cnic, String rawPassword, String status, boolean verified) {
        PasswordHasher.PasswordHash credential = PasswordHasher.hash(rawPassword);
        return new Customer(0, name, phone, email, credential.hash(), credential.salt(), status, cnic, LocalDate.now(), verified, false, null);
    }
    private static Staff staff(String name, String phone, String email, String rawPassword, String role) {
        PasswordHasher.PasswordHash credential = PasswordHasher.hash(rawPassword);
        return new Staff(0, name, phone, email, credential.hash(), credential.salt(), role, "Active");
    }
    private static Admin admin(String name, String phone, String email, String rawPassword) {
        PasswordHasher.PasswordHash credential = PasswordHasher.hash(rawPassword);
        return new Admin(0, name, phone, email, credential.hash(), credential.salt(), "Owner");
    }
    private static LaundryService service(String name, String description, String price, String availability) {
        return new LaundryService(0, name, description, money(price), availability);
    }
    private static InventoryTransaction stockTransaction(InventoryItem item, Supplier supplier, Admin admin, int quantity, String notes) {
        return new InventoryTransaction(0, "Opening stock", quantity, item.getUnitCost(), LocalDateTime.now(), notes, item, supplier, admin);
    }
    private static Order createOrder(OrderDAO orders, OrderItemDAO items, Customer customer, LocalDateTime date,
                                     OrderStatus status, PaymentStatus paymentStatus, LaundryService service,
                                     String itemType, int quantity, int dayOffset) {
        LocalDateTime target = date.plusDays(Math.max(1, dayOffset + 1)).withHour(18).withMinute(0).withSecond(0).withNano(0);
        Order order = new Order(0, customer, date, status, paymentStatus, BigDecimal.ZERO,
                status == OrderStatus.RECEIVED || status == OrderStatus.PROCESSING || status == OrderStatus.READY || status == OrderStatus.COMPLETED ? date.plusHours(1) : null,
                status == OrderStatus.COMPLETED ? date.plusDays(1) : null, date, target,
                status == OrderStatus.CANCELLED ? date.plusMinutes(30) : null, false, null, dayOffset);
        order.addItem(itemType, quantity, "", service.getPricePerItem(), service);
        orders.save(order);
        order.getItems().forEach(items::save);
        orders.update(order);
        if (paymentStatus == PaymentStatus.PAID || paymentStatus == PaymentStatus.PENDING_CASH) {
            String transactionId = paymentStatus == PaymentStatus.PAID ? "DEMO-TX-" + order.getId() : null;
            Payment payment = new Payment(0, order.getTotalAmount(), paymentStatus == PaymentStatus.PAID ? PaymentMethod.CARD : PaymentMethod.CASH,
                    paymentStatus, transactionId, paymentStatus == PaymentStatus.PAID ? date.plusMinutes(5) : null, order, customer);
            new PaymentDAO().save(payment);
            order.setPayment(payment);
            if (paymentStatus == PaymentStatus.PAID) new PaymentDAO().update(payment);
        }
        return order;
    }
}
