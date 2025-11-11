package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.Order;
import tgpr.restaurant.model.OrderItem;
import tgpr.restaurant.view.PayOrderView;

import java.util.List;

public class PayOrderController extends Controller<PayOrderView> {

    private final int orderId;
    private Order order;  // commande à payer

    public PayOrderController(int orderId) {
        this.orderId = orderId;
        this.order = Order.getByKey(orderId);
    }

    @Override
    public PayOrderView getView() {
        return new PayOrderView(this);
    }

    // ===== Exposés à la vue =====
    public Order getOrder() {
        return order;
    }

    public List<OrderItem> getOrderItems() {
        return order != null ? order.getOrderItems() : List.of();
    }

    public double getSubtotal() {
        return getOrderItems().stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();
    }

    public double getReduction() {
        return order != null && order.getDiscount() != null ? order.getDiscount() : 0.0;
    }

    public double getTotal() {
        return Math.max(0, getSubtotal() - getReduction());
    }

    // ===== Actions =====
    public void confirmPayment(Order.PaymentMethod method) {
        if (order == null) throw new IllegalStateException("Commande introuvable.");
        order.setPaymentMethod(method);
        order.save();
        DisplayOrderController.goToGoodDisplayOrderView();
    }

    public void goBack() {
        navigateTo(new DisplayOrderController());
    }
}
