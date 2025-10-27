package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.OrderItem;
import tgpr.restaurant.model.Product;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.model.User;
import tgpr.restaurant.view.DisplayMenuItemView;

import java.util.ArrayList;
import java.util.List;

public class DisplayMenuItemController extends Controller<DisplayMenuItemView> {
    private final DisplayMenuItemView view ;
    private final Product product;

    public DisplayMenuItemController(Product product) {
        this.product = product;
        this.view = new DisplayMenuItemView(this, product);
    }
    public void addToCart(){
        User user = Security.getLoggedUser();
        List<OrderItem> cart = user.getCart();
        cart.add(new OrderItem(0, product.getId(), 1, product.getPrice()));
        user.setCart(cart);
    }

    public void displayCart(){
        User user = Security.getLoggedUser();
        System.out.println(user.getCart());
    }

    @Override
    public DisplayMenuItemView getView() {
        return view;
    }
}
