package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.Order;
import tgpr.restaurant.view.PayOrderView;

public class PayOrderController extends Controller<PayOrderView> {

    private final CreateOrderController parent;

    public PayOrderController(CreateOrderController parent) {
        this.parent = parent;
    }

    @Override
    public PayOrderView getView() {
        return new PayOrderView(this);
    }

    public CreateOrderController getParent() {
        return parent;
    }

    public void confirmPayment(Order.PaymentMethod method) {
        parent.createOrder(method);
    }

    public void goBack() {
        navigateTo(parent);
    }
    public void getDisplayOrderView() {
        navigateTo(new DisplayOrderController());
    }

}
