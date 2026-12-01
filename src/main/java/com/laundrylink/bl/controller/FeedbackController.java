package com.laundrylink.bl.controller;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.exception.ValidationException;
import com.laundrylink.bl.model.Feedback;
import com.laundrylink.bl.model.Order;
import com.laundrylink.bl.model.Reaction;
import com.laundrylink.db.dao.CustomerFeedbackDAO;
import com.laundrylink.db.dao.CustomerOrderDAO;
import java.time.LocalDateTime;
import java.util.List;

/** GRASP Controller for UC5. Only completed, owned orders without prior feedback are eligible. */
public class FeedbackController {
    private static final int MAX_LENGTH = 250;
    private final CustomerOrderDAO orders = new CustomerOrderDAO();
    private final CustomerFeedbackDAO feedback = new CustomerFeedbackDAO();

    public List<Order> eligibleOrders() { return orders.findCompletedOrdersWithoutFeedback(OrderController.currentCustomer().getId()); }
    public String submitFeedback() { return "Choose a completed order and a reaction to share feedback."; }
    public String displayFeedbackForm() { return submitFeedback(); }
    public String displayRatingRequiredMessage() { return "Choose a reaction before submitting feedback."; }
    public String displayLengthWarning(int maxLength) { return "Comments must be " + maxLength + " characters or fewer."; }
    public String displaySubmissionFailure() { return "Feedback could not be submitted. Your feedback was not saved."; }
    public String displayFeedbackConfirmation() { return "Thank you. Your feedback was saved."; }
    public String enterFeedback(int orderID, Reaction reaction, String comments) {
        String problem = validateFeedback(reaction, comments);
        return problem == null ? "Feedback is valid." : problem;
    }

    public String validateFeedback(Reaction reaction, String comments) {
        if (reaction == null) return displayRatingRequiredMessage();
        String value = comments == null ? "" : comments.trim();
        if (value.length() > MAX_LENGTH) return displayLengthWarning(MAX_LENGTH);
        return null;
    }

    /** SSD submitFeedback(orderID,reaction,comments), protected again by the DAO. */
    public void submitFeedback(int orderID, Reaction reaction, String comments) {
        String problem = validateFeedback(reaction, comments);
        if (problem != null) throw new ValidationException(problem);
        Order order = orders.findOrderForCustomer(OrderController.currentCustomer().getId(), orderID)
                .orElseThrow(() -> new ValidationException("Order not found in your account."));
        if (order.getOrderStatus() != com.laundrylink.bl.model.OrderStatus.COMPLETED ||
                eligibleOrders().stream().noneMatch(value -> value.getId() == orderID))
            throw new ValidationException("Feedback is available only for a completed order without existing feedback.");
        Feedback value = new Feedback(0, reaction, comments == null ? "" : comments.trim(), LocalDateTime.now(),
                OrderController.currentCustomer(), order);
        try { feedback.submitForCompletedOrder(OrderController.currentCustomer().getId(), value); }
        catch (DatabaseException exception) { throw exception; }
    }
}
