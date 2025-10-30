package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.OrderItem;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.view.EditCartView;

public class EditCartController extends Controller<EditCartView> {
    private final EditCartView view;
    private final OrderItem article;

    public EditCartController(OrderItem article) {
        this.article = article;
        view = new EditCartView(this, article);
    }

    public void increase() {
        Security.currentCart().setQuantity(article, Security.currentCart().getQuantity(article) +1);
        System.out.println(article);
        view.close();
        navigateTo(new EditCartController(article));

    }
    @Override
    public EditCartView getView() {
        return view;
    }
}
