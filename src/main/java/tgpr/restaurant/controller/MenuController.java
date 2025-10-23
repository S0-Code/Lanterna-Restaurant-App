package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.Product;
import tgpr.restaurant.model.User;
import tgpr.restaurant.view.MenuItemDetailsView;
import tgpr.restaurant.view.MenuView;
import tgpr.restaurant.view.TestView;

import java.util.List;

public class MenuController extends Controller<MenuView> {
    private final MenuView view = new MenuView(this);

    @Override
    public MenuView getView() {
        return view;
    }

    public List<Product> getProducts() {
        return Product.getAll();
    }

    public void displayMenuItemDetails(Product product){
        navigateTo(new MenuItemDetailsController(product));
    }
}
